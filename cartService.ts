import apiClient from './productService';
import { Cart, CartItem } from '../types';

export const cartService = {
  getCart: async (): Promise<Cart> => {
    const response = await apiClient.get('/cart');
    return response.data;
  },

  addToCart: async (productId: number, quantity: number): Promise<Cart> => {
    const response = await apiClient.post('/cart/items', { productId, quantity });
    return response.data;
  },

  updateCartItem: async (productId: number, quantity: number): Promise<Cart> => {
    const response = await apiClient.put(`/cart/items/${productId}`, { quantity });
    return response.data;
  },

  removeFromCart: async (productId: number): Promise<Cart> => {
    const response = await apiClient.delete(`/cart/items/${productId}`);
    return response.data;
  },

  clearCart: async (): Promise<void> => {
    await apiClient.delete('/cart');
  },
};
