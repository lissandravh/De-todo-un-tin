import type { Metadata } from 'next';
import { pageMetadata } from '@/lib/seo';

export const metadata: Metadata = pageMetadata({
  title: 'Tu carrito',
  description: 'Revisa y modifica los productos de tu carrito antes de completar el pedido.',
  path: '/carrito',
  robots: { index: false, follow: false },
});

export default function CarritoLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
