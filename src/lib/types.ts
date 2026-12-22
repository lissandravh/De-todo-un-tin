export type Category = { id: string; name: string;  position: number; slug?: string ;};
export type Product = { id: string; name: string; description: string; price: number; stock: number; available: boolean; image_url: string | null; category_id: string | null; category?: Category | null };
export type StoreSettings = { whatsapp: string; pickup_address: string; payment_methods: string; delivery_description: string };
export type CartItem = { product: Product; quantity: number };
export const DEFAULT_SETTINGS: StoreSettings = { whatsapp: '5355133787', pickup_address: 'Dirección de recogida pendiente de configurar', payment_methods: 'Los métodos de pago serán publicados próximamente.', delivery_description: 'Consulte la tarifa y coordinación del domicilio por WhatsApp.' };
export const DEMO_CATEGORIES: Category[] = [
  { id: 'demo-home', name: 'Hogar', slug: 'hogar', position: 1 },
  { id: 'demo-appliances', name: 'Electrodomésticos', slug: 'electrodomesticos', position: 2 },
  { id: 'demo-utility', name: 'Útiles del hogar', slug: 'utiles-del-hogar', position: 3 },
];export const DEMO_PRODUCTS: Product[] = [
{id:'demo-1',name:'Organizador multiuso',description:'Ejemplo de producto. Sustituye esta ficha desde administración.',price:12.5,stock:8,available:true,image_url:null,category_id:'demo-home',category:DEMO_CATEGORIES[0]},
{id:'demo-2',name:'Lámpara LED',description:'Ejemplo de producto. Añade tu propia foto, descripción y precio.',price:18,stock:5,available:true,image_url:null,category_id:'demo-appliances',category:DEMO_CATEGORIES[1]},
{id:'demo-3',name:'Juego de utensilios',description:'Producto de demostración; no corresponde a un artículo real confirmado.',price:9.75,stock:0,available:false,image_url:null,category_id:'demo-utility',category:DEMO_CATEGORIES[2]}
];
