import type { Metadata } from 'next';
import { pageMetadata } from '@/lib/seo';

export const metadata: Metadata = pageMetadata({
  title: 'Pagos y entregas',
  description:
    'Consulta los métodos de pago, la dirección de recogida y los detalles de entrega de De todo un Tin.',
  path: '/informacion',
});

export default function InformacionLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
