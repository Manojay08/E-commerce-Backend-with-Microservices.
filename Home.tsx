import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { toast } from 'react-toastify';
import ProductCard from '../components/ProductCard';
import SearchBar from '../components/SearchBar';
import { productService } from '../services/productService';
import { cartService } from '../services/cartService';
import { SearchFilters } from '../types';

const Home: React.FC = () => {
  const [filters, setFilters] = useState<SearchFilters>({
    page: 0,
    size: 20,
    sortBy: 'createdDate',
    sortOrder: 'desc',
  });

  const { data, isLoading, error } = useQuery({
    queryKey: ['products', filters],
    queryFn: () => productService.searchProducts(filters),
  });

  const handleSearch = (query: string) => {
    setFilters((prev) => ({ ...prev, query, page: 0 }));
  };

  const handleAddToCart = async (productId: number) => {
    try {
      await cartService.addToCart(productId, 1);
      toast.success('Product added to cart!');
    } catch (error) {
      toast.error('Failed to add product to cart');
      console.error('Add to cart error:', error);
    }
  };

  const handleCategoryFilter = (category: string) => {
    setFilters((prev) => ({ 
      ...prev, 
      category: prev.category === category ? undefined : category,
      page: 0 
    }));
  };

  const handleSortChange = (sortBy: string) => {
    setFilters((prev) => ({ ...prev, sortBy: sortBy as any, page: 0 }));
  };

  const categories = ['Electronics', 'Clothing', 'Books', 'Home & Garden', 'Sports'];

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Hero Section */}
      <div className="bg-gradient-to-r from-primary-600 to-primary-800 text-white py-16">
        <div className="container mx-auto px-4">
          <div className="text-center mb-8">
            <h1 className="text-4xl md:text-5xl font-bold mb-4">
              Welcome to E-Commerce Platform
            </h1>
            <p className="text-xl mb-8">
              Discover amazing products at great prices
            </p>
          </div>
          <div className="flex justify-center">
            <SearchBar onSearch={handleSearch} />
          </div>
        </div>
      </div>

      <div className="container mx-auto px-4 py-8">
        <div className="flex flex-col md:flex-row gap-8">
          {/* Filters Sidebar */}
          <aside className="w-full md:w-64 flex-shrink-0">
            <div className="bg-white rounded-lg shadow-md p-6 sticky top-4">
              <h2 className="text-xl font-bold mb-4">Filters</h2>
              
              {/* Categories */}
              <div className="mb-6">
                <h3 className="font-semibold mb-3">Categories</h3>
                <div className="space-y-2">
                  {categories.map((category) => (
                    <button
                      key={category}
                      onClick={() => handleCategoryFilter(category)}
                      className={`w-full text-left px-3 py-2 rounded-md transition-colors ${
                        filters.category === category
                          ? 'bg-primary-100 text-primary-700 font-medium'
                          : 'hover:bg-gray-100'
                      }`}
                    >
                      {category}
                    </button>
                  ))}
                </div>
              </div>

              {/* Sort By */}
              <div className="mb-6">
                <h3 className="font-semibold mb-3">Sort By</h3>
                <select
                  value={filters.sortBy}
                  onChange={(e) => handleSortChange(e.target.value)}
                  className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary-500"
                >
                  <option value="createdDate">Newest</option>
                  <option value="price">Price: Low to High</option>
                  <option value="rating">Highest Rated</option>
                </select>
              </div>

              {/* Clear Filters */}
              {(filters.category || filters.query) && (
                <button
                  onClick={() => setFilters({ page: 0, size: 20, sortBy: 'createdDate', sortOrder: 'desc' })}
                  className="w-full bg-gray-200 hover:bg-gray-300 text-gray-700 px-4 py-2 rounded-md transition-colors"
                >
                  Clear Filters
                </button>
              )}
            </div>
          </aside>

          {/* Products Grid */}
          <main className="flex-1">
            {isLoading && (
              <div className="flex justify-center items-center h-64">
                <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
              </div>
            )}

            {error && (
              <div className="bg-red-50 border border-red-200 text-red-600 px-4 py-3 rounded-lg">
                Error loading products. Please try again later.
              </div>
            )}

            {data && data.content.length === 0 && (
              <div className="text-center py-12">
                <p className="text-xl text-gray-600">No products found</p>
              </div>
            )}

            {data && data.content.length > 0 && (
              <>
                <div className="mb-6 flex items-center justify-between">
                  <p className="text-gray-600">
                    Showing {data.content.length} of {data.totalElements} products
                  </p>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                  {data.content.map((product) => (
                    <ProductCard
                      key={product.id}
                      product={product}
                      onAddToCart={handleAddToCart}
                    />
                  ))}
                </div>

                {/* Pagination */}
                {data.totalPages > 1 && (
                  <div className="mt-8 flex justify-center">
                    <div className="flex gap-2">
                      <button
                        onClick={() => setFilters((prev) => ({ ...prev, page: prev.page! - 1 }))}
                        disabled={filters.page === 0}
                        className="px-4 py-2 bg-white border border-gray-300 rounded-md disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50"
                      >
                        Previous
                      </button>
                      <span className="px-4 py-2">
                        Page {(filters.page || 0) + 1} of {data.totalPages}
                      </span>
                      <button
                        onClick={() => setFilters((prev) => ({ ...prev, page: prev.page! + 1 }))}
                        disabled={filters.page! >= data.totalPages - 1}
                        className="px-4 py-2 bg-white border border-gray-300 rounded-md disabled:opacity-50 disabled:cursor-not-allowed hover:bg-gray-50"
                      >
                        Next
                      </button>
                    </div>
                  </div>
                )}
              </>
            )}
          </main>
        </div>
      </div>
    </div>
  );
};

export default Home;
