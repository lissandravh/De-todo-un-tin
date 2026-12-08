import type { Metadata } from 'next';
import { pageMetadata } from '@/lib/seo';

export const metadata: Metadata = pageMetadata({
  title: 'Transportes y mudanzas',
  description:
    'Taxi en carro, moto, microbús y triciclo, además de carga pesada y mudanzas en La Habana. Coordina tu servicio por WhatsApp.',
  path: '/transportes',
});

export default function TransportesLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
