import type { Metadata } from 'next';
import { pageMetadata } from '@/lib/seo';

export const metadata: Metadata = pageMetadata({
  title: 'Solicitar taxi',
  description:
    'Solicita tu taxi en La Habana por WhatsApp. Elige el tipo de vehículo, indica tu ruta y coordina el servicio en minutos.',
  path: '/taxi',
});

export default function TaxiLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
