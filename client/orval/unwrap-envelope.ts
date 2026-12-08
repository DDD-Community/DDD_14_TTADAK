// 스펙은 성공 응답을 allOf [ApiResponse, { data }]로 적어서, 그대로 생성하면 반환 타입이 `ApiResponse & { data?: X }`가 된다.
// 생성 전에 2xx 응답 스키마를 data 스키마로 바꾸고, 런타임에서는 apiClient가 봉투에서 data를 꺼낸다.

const ENVELOPE_REF = '#/components/schemas/ApiResponse';

type Schema = Record<string, unknown>;

const isObject = (v: unknown): v is Record<string, unknown> =>
  typeof v === 'object' && v !== null && !Array.isArray(v);

export const envelopeDataSchema = (schema: unknown): Schema | undefined => {
  if (!isObject(schema) || !Array.isArray(schema.allOf)) return undefined;
  const parts: unknown[] = schema.allOf;
  const hasEnvelope = parts.some((p) => isObject(p) && p.$ref === ENVELOPE_REF);
  if (!hasEnvelope) return undefined;
  for (const p of parts) {
    if (isObject(p) && isObject(p.properties) && isObject(p.properties.data)) {
      return p.properties.data;
    }
  }
  return undefined;
};

/** 타입도 참조도 없는 스키마(`{ nullable: true, example: null }`)는 데이터가 없다는 뜻이다. */
const isEmptyData = (schema: Schema) =>
  !('$ref' in schema) &&
  !('type' in schema) &&
  !('allOf' in schema) &&
  !('oneOf' in schema) &&
  !('anyOf' in schema) &&
  !('items' in schema) &&
  !('properties' in schema);

const valuesOf = (v: unknown) => (isObject(v) ? Object.values(v) : []);

const isEnvelopeValue = (v: unknown): v is { data: unknown } =>
  isObject(v) && 'result' in v && 'data' in v;

/** 예시도 data만 남긴다. 봉투째 두면 mock 값이 벗긴 타입과 어긋난다. */
const unwrapExamples = (media: Record<string, unknown>) => {
  if (isEnvelopeValue(media.example)) media.example = media.example.data;
  for (const example of valuesOf(media.examples)) {
    if (isObject(example) && isEnvelopeValue(example.value)) example.value = example.value.data;
  }
};

export const unwrapEnvelope = <T>(spec: T): T => {
  if (!isObject(spec)) return spec;

  for (const pathItem of valuesOf(spec.paths)) {
    for (const operation of valuesOf(pathItem)) {
      if (!isObject(operation) || !isObject(operation.responses)) continue;

      for (const [status, response] of Object.entries(operation.responses)) {
        if (!status.startsWith('2') || !isObject(response) || !isObject(response.content)) continue;
        const json = response.content['application/json'];
        if (!isObject(json)) continue;
        const data = envelopeDataSchema(json.schema);
        if (!data) continue;

        if (isEmptyData(data)) {
          delete response.content;
        } else {
          json.schema = data;
          unwrapExamples(json);
        }
      }
    }
  }
  return spec;
};
