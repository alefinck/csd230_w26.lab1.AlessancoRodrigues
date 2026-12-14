import api from './api.js';
import { useState, useEffect, useCallback } from 'react';
import { Routes, Route, useNavigate } from 'react-router';
import NavBar from './NavBar.jsx';
import Home from './Home.jsx';
import AddBookForm from './AddBookForm.jsx';
import BookList from './BookList.jsx';
import MagazineList from './MagazineList.jsx';
import AddMagazineForm from './AddMagazineForm.jsx';
import DiscMagList from './DiscMagList.jsx';
import AddDiscMagForm from './AddDiscMagForm.jsx';
import AuthProvider from './AuthProvider.jsx';
import useAuth from './useAuth.js';
import Login from './Login.jsx';
import ProtectedRoute from './ProtectedRoute.jsx';
import DisplayCart from './DisplayCart.jsx';
import './App.css';

function useCatalogResource(endpoint, token, initialValue = []) {
    const [items, setItems] = useState(initialValue);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');

    useEffect(() => {
        let active = true;
        setLoading(true);
        setError('');
        api.get(endpoint)
            .then(res => {
                if (active && localStorage.getItem('token') === token) {
                    setItems(endpoint === '/carts/mine' && res.status === 204 ? null : res.data);
                }
            })
            .catch(err => {
                if (active && localStorage.getItem('token') === token) setError(err.message);
            })
            .finally(() => {
                if (active && localStorage.getItem('token') === token) setLoading(false);
            });
        return () => { active = false; };
    }, [endpoint, token]);

    return { items, setItems, loading, setLoading, error, setError };
}

function AdminOnly({ isAdmin, children }) {
    return isAdmin ? children : <p role="alert" className="alert-banner">Administrator access is required.</p>;
}

export default function App() {
    return (
        <AuthProvider>
            <div className="store-shell">
                <Routes>
                    <Route path="/login" element={<Login />} />
                    <Route element={<ProtectedRoute />}>
                        <Route path="*" element={<StorefrontSession />} />
                    </Route>
                </Routes>
            </div>
        </AuthProvider>
    );
}

function StorefrontSession() {
    const { token } = useAuth();
    return <StorefrontApp key={token} />;
}

function StorefrontApp() {
    const { token, isAdmin } = useAuth();
    const isCurrent = useCallback(() => localStorage.getItem('token') === token, [token]);
    const navigate = useNavigate();

    const {
        items: cart,
        setItems: setCart,
        loading: cartLoading,
        error: cartError,
        setError: setCartError,
    } = useCatalogResource('/carts/mine', token, null);
    const [cartPending, setCartPending] = useState(false);

    const {
        items: books,
        setItems: setBooks,
        loading: booksLoading,
        error: booksError,
        setError: setBooksError,
    } = useCatalogResource('/books', token, []);

    const {
        items: magazines,
        setItems: setMagazines,
        loading: magazinesLoading,
        error: magazinesError,
        setError: setMagazinesError,
    } = useCatalogResource('/magazines', token, []);

    const {
        items: discMags,
        setItems: setDiscMags,
        loading: discMagsLoading,
        error: discMagsError,
        setError: setDiscMagsError,
    } = useCatalogResource('/discmags', token, []);

    async function changeCart(productId, remove = false) {
        if (cartLoading || cartPending || !isCurrent()) return;
        setCartError('');
        setCartPending(true);
        try {
            const path = `/carts/mine/products/${productId}`;
            const response = remove ? await api.delete(path) : await api.post(path);
            if (isCurrent()) setCart(response.status === 204 ? null : response.data);
        } catch (err) {
            if (isCurrent()) setCartError(err.message);
        } finally {
            if (isCurrent()) setCartPending(false);
        }
    }

    function createCatalogHandlers(endpoint, setList, setErr, confirmMessage, redirectPath = null) {
        return {
            onAdded(savedItem) {
                if (!isCurrent()) return;
                setList(prev => [...prev, savedItem]);
                if (redirectPath) navigate(redirectPath);
            },
            async onDelete(id) {
                if (!window.confirm(confirmMessage)) return;
                setErr('');
                try {
                    await api.delete(`${endpoint}/${id}`);
                    if (!isCurrent()) return;
                    setList(prev => prev.filter(item => item.id !== id));
                } catch (err) {
                    if (isCurrent()) setErr(err.message);
                }
            },
            async onUpdate(id, data) {
                const response = await api.put(`${endpoint}/${id}`, data);
                if (!isCurrent()) return;
                const updatedItem = response.data;
                setList(prev => prev.map(item => (item.id === id ? updatedItem : item)));
            },
        };
    }

    const bookActions = createCatalogHandlers('/books', setBooks, setBooksError, 'Delete this book?', '/inventory');
    const magazineActions = createCatalogHandlers('/magazines', setMagazines, setMagazinesError, 'Delete this magazine?');
    const discMagActions = createCatalogHandlers('/discmags', setDiscMags, setDiscMagsError, 'Delete this disc magazine?');

    const catalogBusy = cartLoading || cartPending;

    return (
        <>
            <NavBar cartCount={cart?.products?.length ?? 0} />
            <main className="store-main">
                {cartError && <p role="status" className="status-banner">Cart: {cartError}</p>}
                <Routes>
                    <Route path="/" element={<Home />} />
                    <Route
                        path="/inventory"
                        element={
                            <BookList
                                books={books}
                                loading={booksLoading}
                                error={booksError}
                                onDelete={bookActions.onDelete}
                                onUpdate={bookActions.onUpdate}
                                canManage={isAdmin}
                                onAddToCart={changeCart}
                                cartPending={catalogBusy}
                            />
                        }
                    />
                    <Route
                        path="/cart"
                        element={
                            <DisplayCart
                                cart={cart}
                                loading={cartLoading}
                                error={cartError}
                                pending={cartPending}
                                onRemove={id => changeCart(id, true)}
                            />
                        }
                    />
                    <Route
                        path="/add"
                        element={
                            <AdminOnly isAdmin={isAdmin}>
                                <AddBookForm onBookAdded={bookActions.onAdded} />
                            </AdminOnly>
                        }
                    />
                    <Route
                        path="/magazines"
                        element={
                            <MagazineList
                                magazines={magazines}
                                loading={magazinesLoading}
                                error={magazinesError}
                                onDelete={magazineActions.onDelete}
                                onUpdate={magazineActions.onUpdate}
                                onAddToCart={changeCart}
                                cartPending={catalogBusy}
                            />
                        }
                    />
                    <Route
                        path="/add-magazine"
                        element={
                            <AdminOnly isAdmin={isAdmin}>
                                <AddMagazineForm onMagazineAdded={magazineActions.onAdded} />
                            </AdminOnly>
                        }
                    />
                    <Route
                        path="/discmags"
                        element={
                            <DiscMagList
                                discMags={discMags}
                                loading={discMagsLoading}
                                error={discMagsError}
                                onDelete={discMagActions.onDelete}
                                onUpdate={discMagActions.onUpdate}
                                onAddToCart={changeCart}
                                cartPending={catalogBusy}
                                canManage={isAdmin}
                            />
                        }
                    />
                    <Route
                        path="/add-discmag"
                        element={
                            <AdminOnly isAdmin={isAdmin}>
                                <AddDiscMagForm onDiscMagAdded={discMagActions.onAdded} />
                            </AdminOnly>
                        }
                    />
                    <Route path="*" element={<h2>Page not found</h2>} />
                </Routes>
            </main>
        </>
    );
}