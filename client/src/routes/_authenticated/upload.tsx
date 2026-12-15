import { createFileRoute } from '@tanstack/react-router';

import { UploadPage } from '@/pages/upload/UploadPage';

export const Route = createFileRoute('/_authenticated/upload')({
  component: UploadPage,
});
