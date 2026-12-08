import type { MetadataRoute } from 'next';
import { SITE_URL } from '@/lib/seo';
import { createServerSupabase } from '@/lib/supabase-server';

export default async function sitemap(): Promise<MetadataRoute.Sitemap> {
  const now = new Date();

  const staticRoutes: MetadataRoute.Sitemap = [
    { url: `${SITE_URL}/`, lastModified: now, changeFrequency: 'weekly', priority: 1 },
    { url: `${SITE_URL}/transportes`, lastModified: now, changeFrequency: 'monthly', priority: 0.7 },
    { url: `${SITE_URL}/taxi`, lastModified: now, changeFrequency: 'monthly', priority: 0.7 },
    { url: `${SITE_URL}/informacion`, lastModified: now, changeFrequency: 'monthly', priority: 0.6 },
  ];

  let productRoutes: MetadataRoute.Sitemap = [];

  try {
    if (process.env.NEXT_PUBLIC_SUPABASE_URL && process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY) {
      const supabase = createServerSupabase();
      const { data } = await supabase
        .from('products')
        .select('id, created_at')
        .eq('available', true);

      if (data) {
        productRoutes = data.map((product) => ({
          url: `${SITE_URL}/producto/${product.id}`,
          lastModified: product.created_at ? new Date(product.created_at) : now,
          changeFrequency: 'weekly' as const,
          priority: 0.8,
        }));
      }
    }
  } catch (error) {
    console.error('No se pudieron cargar los productos para el sitemap', error);
  }

  return [...staticRoutes, ...productRoutes];
}
