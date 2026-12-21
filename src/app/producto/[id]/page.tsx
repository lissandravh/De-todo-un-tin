import type { Metadata } from 'next';
import { createServerSupabase } from '@/lib/supabase-server';
import { SITE_NAME, SITE_URL } from '@/lib/seo';
import ProductDetailClient from './ProductDetailClient';

type Props = { params: Promise<{ id: string }> };

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  const { id } = await params;
  const canonical = `/producto/${id}`;

  try {
    if (process.env.NEXT_PUBLIC_SUPABASE_URL && process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY) {
      const supabase = createServerSupabase();
      const { data: product } = await supabase
        .from('products')
        .select('id,name,description,image_url,available,category:categories(name)')
        .eq('id', id)
        .maybeSingle();

      if (product) {
        const categoryValue = Array.isArray(product.category) ? product.category[0] : product.category;
        const categoryName = categoryValue && 'name' in categoryValue ? categoryValue.name : '';
        const description = (product.description || `Descubre ${product.name} en De todo un Tin. Compra en línea en La Habana y coordina tu pedido por WhatsApp.`).replace(/\s+/g, ' ').slice(0, 160);
        const title = `${product.name} | Comprar en La Habana`;
        const image = product.image_url || '/icon.png';
        return {
          title,
          description,
          alternates: { canonical },
          robots: product.available ? { index: true, follow: true } : { index: false, follow: true },
          openGraph: {
            type: 'website',
            locale: 'es_CU',
            url: `${SITE_URL}${canonical}`,
            siteName: SITE_NAME,
            title,
            description: categoryName ? `${description} Categoría: ${categoryName}.` : description,
            images: [{ url: image, alt: product.name }],
          },
          twitter: { card: 'summary_large_image', title, description, images: [image] },
        };
      }
    }
  } catch (error) {
    console.error('No se pudieron generar los metadatos del producto:', error);
  }

  return {
    title: 'Producto no encontrado',
    description: 'Consulta el catálogo de De todo un Tin.',
    alternates: { canonical },
    robots: { index: false, follow: true },
  };
}

export default function ProductPage() {
  return <ProductDetailClient />;
}
