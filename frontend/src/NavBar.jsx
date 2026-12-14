import { NavLink, Link, useNavigate } from 'react-router';
import useAuth from './useAuth.js';

export default function NavBar({ cartCount }) {
    const { logout, isAdmin } = useAuth();
    const navigate = useNavigate();

    const linkClass = ({ isActive }) => (isActive ? 'nav-link active' : 'nav-link');

    function handleLogout() {
        logout();
        navigate('/login', { replace: true });
    }

    return (
        <header className="store-header">
            <div className="store-header-inner">
                <Link to="/" className="store-brand">
                    <span className="brand-mark">FOLIO</span>
                    <span className="brand-sub">Retail Catalog</span>
                </Link>

                <nav className="store-nav" aria-label="Primary navigation">
                    <div className="nav-group">
                        <NavLink to="/" end className={linkClass}>Home</NavLink>
                        <NavLink to="/inventory" className={linkClass}>Books</NavLink>
                        <NavLink to="/magazines" className={linkClass}>Magazines</NavLink>
                        <NavLink to="/discmags" className={linkClass}>Disc Magazines</NavLink>
                    </div>

                    {isAdmin && (
                        <div className="nav-group nav-admin">
                            <NavLink to="/add" className={linkClass}>+ Book</NavLink>
                            <NavLink to="/add-magazine" className={linkClass}>+ Magazine</NavLink>
                            <NavLink to="/add-discmag" className={linkClass}>+ Disc Mag</NavLink>
                        </div>
                    )}

                    <div className="nav-actions">
                        <NavLink to="/cart" className={({ isActive }) => `cart-pill ${isActive ? 'active' : ''}`}>
                            Cart <span>{cartCount}</span>
                        </NavLink>
                        <button type="button" className="btn-ghost" onClick={handleLogout}>
                            Logout
                        </button>
                    </div>
                </nav>
            </div>
        </header>
    );
}