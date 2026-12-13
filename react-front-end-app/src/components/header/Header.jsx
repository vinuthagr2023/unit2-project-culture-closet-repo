import { Link } from "react-router-dom";
import "./Header.css";

function Header({ user, onLogout }) {
    const isLoggedIn = Boolean(user);
  const displayName = user?.fullName || user?.email || user;
    return (
        <header className="main-header">
            <div className="header-brand">
                <h1 className="title">Culture Closet</h1>
                <h2 className="logo">Heritage kids</h2>

                <nav className="nav">
                    <div className="nav-left">
                        <Link to="/">Home</Link>
                        <Link to="/about">About</Link>
                        <Link to="/my-requests">My Requests</Link>
                        <Link to="/browse-dresses">BrowseDresses</Link>
                        <Link to={isLoggedIn ? "/add-dress" : "/login"}>DonateDresses</Link>
                        <Link to="/recent-dresses" >
                            Recent Dresses
                        </Link>
                        <Link to="/wishlist">My Wishlist ❤️</Link>
                    </div>
                    <div className="nav-right">
                        {!isLoggedIn && (
                            <div className="login">
                                <Link to="/login" className="user-login">
                                    Login
                                </Link>
                                <Link to="/register" className="user-register">
                                    Register
                                </Link>
                            </div>
                        )}


                        {/* User Session Info */}
                        {isLoggedIn && (
                            <div className="user-session">
                                <span>Welcome, <strong>{displayName}</strong>!</span>
                                <button type="button" onClick={onLogout}>Logout</button>
                            </div>
                        )}
                    </div>
                </nav>
            </div>
        </header>

    );
}
export default Header;