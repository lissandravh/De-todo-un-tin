'use client';

import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import type { CartItem, Product } from '@/lib/types';

type StoreContextType = {
  items: CartItem[];
  count: number;
  add: (p: Product, qty?: number) => void;
  setQty: (id: string, qty: number) => void;
  remove: (id: string) => void;
  clear: () => void;
};

const STORAGE_KEY = 'detodountin-cart';
const Ctx = createContext<StoreContextType | null>(null);

/**
 * Older carts may still contain image URLs from Supabase Storage even after
 * the product records have been migrated to Cloudinary. Never request those
 * legacy URLs from the cart: the catalog will provide the current image URL
 * the next time the customer adds the product again.
 */
function removeLegacyStorageImageUrl(url: string | null): string | null {
  if (!url) return null;

  try {
    const parsed = new URL(url);
    const isSupabaseStorage =
      parsed.hostname.endsWith('.supabase.co') &&
      parsed.pathname.includes('/storage/v1/object/');

    return isSupabaseStorage ? null : url;
  } catch {
    return url;
  }
}

function sanitizeSavedCart(value: unknown): CartItem[] {
  if (!Array.isArray(value)) return [];

  return value
    .filter(
      (item): item is CartItem =>
        Boolean(
          item &&
            typeof item === 'object' &&
            item.product &&
            typeof item.product.id === 'string' &&
            typeof item.quantity === 'number'
        )
    )
    .map((item) => ({
      ...item,
      product: {
        ...item.product,
        image_url: removeLegacyStorageImageUrl(item.product.image_url),
      },
    }));
}

export function StoreProvider({ children }: { children: React.ReactNode }) {
  const [items, setItems] = useState<CartItem[]>([]);

  useEffect(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) setItems(sanitizeSavedCart(JSON.parse(saved)));
    } catch {
      // Ignore malformed or unavailable local cart data.
    }
  }, []);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
    } catch {
      // Cart persistence is best-effort when browser storage is unavailable.
    }
  }, [items]);

  const value = useMemo<StoreContextType>(
    () => ({
      items,
      count: items.reduce((count, item) => count + item.quantity, 0),
      add: (product, qty = 1) =>
        setItems((current) => {
          const found = current.find((item) => item.product.id === product.id);
          const nextQuantity = found
            ? Math.min(found.quantity + qty, Math.max(product.stock, 1))
            : Math.min(qty, Math.max(product.stock, 1));

          if (found) {
            return current.map((item) =>
              item.product.id === product.id
                ? { ...item, product, quantity: nextQuantity }
                : item
            );
          }

          return [...current, { product, quantity: nextQuantity }];
        }),
      setQty: (id, qty) =>
        setItems((current) =>
          current.map((item) =>
            item.product.id === id
              ? {
                  ...item,
                  quantity: Math.max(1, Math.min(qty, item.product.stock || 1)),
                }
              : item
          )
        ),
      remove: (id) => setItems((current) => current.filter((item) => item.product.id !== id)),
      clear: () => setItems([]),
    }),
    [items]
  );

  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useStore() {
  const value = useContext(Ctx);
  if (!value) throw new Error('useStore requiere StoreProvider');
  return value;
}
