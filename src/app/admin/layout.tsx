import type { Metadata } from 'next';
import { pageMetadata } from '@/lib/seo';

export const metadata: Metadata = pageMetadata({
  title: 'Administración',
  description: 'Panel privado de administración de De todo un Tin.',
  path: '/admin',
  robots: { index: false, follow: false },
});

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  return <>{children}</>;
}
