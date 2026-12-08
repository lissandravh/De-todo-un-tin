import type { Metadata } from 'next';
import { pageMetadata } from '@/lib/seo';

export const metadata: Metadata = pageMetadata({
  title: 'Datos del pedido',
  description: 'Completa tus datos de contacto y entrega para preparar tu pedido por WhatsApp.',
  path: '/pedido',
  robots: { index: false, follow: false },
});

export default function PedidoLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
