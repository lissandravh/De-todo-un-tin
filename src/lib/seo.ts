import type { Metadata } from 'next';

export const SITE_URL = (process.env.NEXT_PUBLIC_SITE_URL || 'https://de-todo-un-tin.vercel.app').replace(/\/$/, '');
export const SITE_NAME = 'De todo un Tin';
export const SITE_DESCRIPTION =
  'Compra productos para tu hogar en La Habana y solicita tu taxi. Explora el catálogo de De todo un Tin y coordina todo por WhatsApp de forma rápida y sencilla.';
export const SITE_IMAGE = '/icon.png';

type PageMetaArgs = {
  title: string;
  description: string;
  path: string;
  image?: string | null;
  robots?: Metadata['robots'];
};

export function pageMetadata({ title, description, path, image, robots }: PageMetaArgs): Metadata {
  const url = `${SITE_URL}${path}`;
  const imageUrl = image || SITE_IMAGE;

  return {
    title,
    description,
    alternates: { canonical: path },
    openGraph: {
      type: 'website',
      locale: 'es_CU',
      url,
      siteName: SITE_NAME,
      title,
      description,
      images: [{ url: imageUrl, alt: title }],
    },
    twitter: {
      card: 'summary_large_image',
      title,
      description,
      images: [imageUrl],
    },
    ...(robots ? { robots } : {}),
  };
}
