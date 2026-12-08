// 타닥 FE 전용 lint 규칙 (oxlint JS plugin).
// 메시지에는 "무엇이 틀렸고 어떻게 고치는지"를 쓴다. 에이전트가 그대로 읽고 고친다.

const LAYERS = ['shared', 'features', 'pages', 'routes', 'app']; // 아래 → 위. 위 레이어만 아래를 import할 수 있다.
// 생성된 라우트 트리(src/routeTree.gen.ts)는 routes 레이어로 본다. pages·features가 routes를 우회해 가져오지 못하게 한다.
const layerOf = (p) =>
  /(?:^@\/|\/src\/)routeTree\.gen(?:\.ts)?$/.test(p)
    ? 'routes'
    : p.match(/(?:^@\/|\/src\/)(shared|features|pages|routes|app)(?:\/|$)/)?.[1];
const featureOf = (p) => p.match(/(?:^@\/|\/src\/)features\/([^/]+)/)?.[1];
const DOC = '(docs/specs/client-architecture.md)';

export default {
  meta: { name: 'ttadak' },
  rules: {
    architecture: {
      create(context) {
        const from = layerOf(context.filename);
        if (!from) return {};
        const fromFeature = featureOf(context.filename);

        const check = (node, src) => {
          if (typeof src !== 'string') return;
          const to = layerOf(src);
          if (!to) return;
          if (LAYERS.indexOf(to) > LAYERS.indexOf(from)) {
            context.report({
              node,
              message: `${from}/에서 ${to}/를 import할 수 없습니다. 의존 방향은 app → routes → pages → features → shared 입니다. ${DOC}`,
            });
          }
          const toFeature = featureOf(src);
          if (!toFeature || toFeature === fromFeature) return;
          if (from === 'features') {
            context.report({
              node,
              message: `features/${fromFeature}에서 features/${toFeature}를 import할 수 없습니다. pages/에서 조립하거나 공통 코드는 shared/로 옮기세요. ${DOC}`,
            });
          } else if (src !== `@/features/${toFeature}`) {
            context.report({
              node,
              message: `feature 내부 파일(${src})을 직접 import하지 말고 '@/features/${toFeature}'(index.ts)로 공개된 것만 쓰세요. ${DOC}`,
            });
          }
        };

        return {
          ImportDeclaration: (node) => check(node, node.source.value),
          ExportNamedDeclaration: (node) => node.source && check(node, node.source.value),
          ExportAllDeclaration: (node) => check(node, node.source.value),
          ImportExpression: (node) => check(node, node.source?.value),
        };
      },
    },
    'no-arbitrary-color': {
      create(context) {
        // 색은 src/index.css의 토큰만 쓴다. bg-[#ff8d23], text-[rgb(0,0,0)], style={{ color: '#fff' }}를 막는다.
        const COLOR_VALUE = /#[0-9a-f]{3,8}\b|\b(?:rgba?|hsla?|hwb|oklch|oklab|lab|lch|color)\(/i;
        // bg-[#fff], !bg-[#fff], hover:bg-[#fff], [color:#fff], [--x:#fff]. content-['#1']은 글자 내용이라 뺀다
        const ARBITRARY = /(?:^|[\s:!])(?:([\w-]+)-)?\[([^\]]+)\]/g;
        const DESIGN_DOC = '(docs/specs/client-design-color.md)';
        const checkClass = (node, text) => {
          for (const [, utility, value] of text.matchAll(ARBITRARY)) {
            if (utility === 'content') continue;
            if (COLOR_VALUE.test(value) || value.startsWith('color:')) {
              context.report({
                node,
                message: `색 값을 직접 쓰지 말고 토큰을 쓰세요(예: bg-brand, text-primary, border-default). 필요한 색이 없으면 디자이너에게 묻고 src/index.css에 토큰을 더하세요. ${DESIGN_DOC}`,
              });
              return;
            }
          }
        };
        const isStyleObject = (node) =>
          node.parent?.type === 'JSXExpressionContainer' &&
          node.parent.parent?.type === 'JSXAttribute' &&
          node.parent.parent.name?.name === 'style';
        return {
          Literal: (node) => typeof node.value === 'string' && checkClass(node, node.value),
          TemplateElement: (node) => checkClass(node, node.value.cooked ?? node.value.raw),
          ObjectExpression(node) {
            if (!isStyleObject(node)) return;
            for (const prop of node.properties) {
              const textOf = (value) =>
                value?.type === 'Literal'
                  ? String(value.value)
                  : value?.type === 'TemplateLiteral'
                    ? value.quasis.map((q) => q.value.raw).join('')
                    : value?.type === 'ConditionalExpression'
                      ? `${textOf(value.consequent)} ${textOf(value.alternate)}`
                      : value?.type === 'LogicalExpression'
                        ? `${textOf(value.left)} ${textOf(value.right)}`
                        : '';
              const text = textOf(prop.value);
              if (COLOR_VALUE.test(text)) {
                context.report({
                  node: prop,
                  message: `style에 색 값을 직접 쓰지 말고 className에 토큰을 쓰세요(예: text-primary). ${DESIGN_DOC}`,
                });
              }
            }
          },
        };
      },
    },
    'no-env-mode': {
      create(context) {
        return {
          MemberExpression(node) {
            const obj = node.object;
            const name = node.property?.name;
            if (
              obj?.type === 'MemberExpression' &&
              obj.object?.type === 'MetaProperty' &&
              obj.property?.name === 'env' &&
              ['MODE', 'PROD', 'DEV'].includes(name)
            ) {
              context.report({
                node,
                message: `import.meta.env.${name} 대신 import.meta.env.VITE_APP_ENV로 분기하세요. (docs/specs/client-tooling.md)`,
              });
            }
          },
        };
      },
    },
  },
};
