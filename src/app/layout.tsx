import type { Metadata, Viewport } from 'next';
import './globals.css';
import { StoreProvider } from '@/components/StoreProvider';
import Header from '@/components/Header';
import Link from 'next/link';
import { Analytics } from '@vercel/analytics/next';
import { SITE_DESCRIPTION, SITE_IMAGE, SITE_NAME, SITE_URL } from '@/lib/seo';

export const metadata: Metadata = {
  metadataBase: new URL(SITE_URL),
  applicationName: SITE_NAME,
  icons: {
    icon: '/icon.png',
  },
  title: {
    default: 'De todo un Tin | Tienda y taxi en La Habana',
    template: `%s | ${SITE_NAME}`,
  },
  description: SITE_DESCRIPTION,
  alternates: { canonical: '/' },
  openGraph: {
    type: 'website',
    locale: 'es_CU',
    url: SITE_URL,
    siteName: SITE_NAME,
    title: 'De todo un Tin | Tienda y taxi en La Habana',
    description: SITE_DESCRIPTION,
    images: [{ url: SITE_IMAGE, alt: SITE_NAME }],
  },
  twitter: {
    card: 'summary_large_image',
    title: 'De todo un Tin | Tienda y taxi en La Habana',
    description: SITE_DESCRIPTION,
    images: [SITE_IMAGE],
  },
  robots: { index: true, follow: true },
};

export const viewport: Viewport = {
  themeColor: '#155eef',
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="es" suppressHydrationWarning>
      <body>
        <StoreProvider>
          <Header />
          <main>{children}</main>
          <footer className="flex items-center justify-between gap-5 border-t border-line bg-white px-[max(24px,calc((100vw_-_1160px)/2))] py-7 text-[.84rem] text-[#52617a] max-[600px]:flex-col max-[600px]:items-start max-[600px]:gap-3.5 max-[600px]:px-[18px] max-[600px]:py-[22px]">
            <div>
              <strong className="font-display text-brand-dark">De todo un Tin</strong>
              <p className="mt-[5px] text-muted">Catálogo independiente · La Habana, Cuba</p>
            </div>
            <Link href="/informacion" className="font-bold text-brand">Métodos de pago y entregas</Link>
          </footer>
        </StoreProvider>
        <Analytics />
      </body>
    </html>
  );
}