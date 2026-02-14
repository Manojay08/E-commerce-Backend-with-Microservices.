import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import Home from './pages/Home';
import './index.css';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
    },
  },
});

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <Router>
        <div className="min-h-screen bg-gray-50">
          {/* Navigation */}
          <nav className="bg-white shadow-md">
            <div className="container mx-auto px-4">
              <div className="flex items-center justify-between h-16">
                <Link to="/" className="text-2xl font-bold text-primary-600">
                  E-Commerce
                </Link>
                
                <div className="flex items-center space-x-6">
                  <Link
                    to="/"
                    className="text-gray-700 hover:text-primary-600 font-medium transition-colors"
                  >
                    Home
                  </Link>
                  <Link
                    to="/products"
                    className="text-gray-700 hover:text-primary-600 font-medium transition-colors"
                  >
                    Products
                  </Link>
                  <Link
                    to="/cart"
                    className="relative text-gray-700 hover:text-primary-600 font-medium transition-colors"
                  >
                    <svg
                      className="w-6 h-6"
                      fill="none"
                      stroke="currentColor"
                      viewBox="0 0 24 24"
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        strokeWidth={2}
                        d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"
                      />
                    </svg>
                  </Link>
                  <Link
                    to="/login"
                    className="bg-primary-600 hover:bg-primary-700 text-white px-4 py-2 rounded-md font-medium transition-colors"
                  >
                    Login
                  </Link>
                </div>
              </div>
            </div>
          </nav>

          {/* Main Content */}
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/products" element={<Home />} />
            {/* Add more routes as needed */}
          </Routes>

          {/* Footer */}
          <footer className="bg-gray-800 text-white mt-12">
            <div className="container mx-auto px-4 py-8">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
                <div>
                  <h3 className="text-xl font-bold mb-4">E-Commerce</h3>
                  <p className="text-gray-400">
                    Your one-stop shop for all your needs. Quality products at great prices.
                  </p>
                </div>
                <div>
                  <h4 className="text-lg font-semibold mb-4">Quick Links</h4>
                  <ul className="space-y-2">
                    <li>
                      <Link to="/" className="text-gray-400 hover:text-white transition-colors">
                        Home
                      </Link>
                    </li>
                    <li>
                      <Link to="/products" className="text-gray-400 hover:text-white transition-colors">
                        Products
                      </Link>
                    </li>
                    <li>
                      <Link to="/about" className="text-gray-400 hover:text-white transition-colors">
                        About Us
                      </Link>
                    </li>
                  </ul>
                </div>
                <div>
                  <h4 className="text-lg font-semibold mb-4">Contact</h4>
                  <p className="text-gray-400">Email: support@ecommerce.com</p>
                  <p className="text-gray-400">Phone: (555) 123-4567</p>
                </div>
              </div>
              <div className="border-t border-gray-700 mt-8 pt-8 text-center text-gray-400">
                <p>&copy; 2024 E-Commerce Platform. All rights reserved.</p>
              </div>
            </div>
          </footer>
        </div>
      </Router>
      <ToastContainer position="bottom-right" />
    </QueryClientProvider>
  );
}

export default App;
