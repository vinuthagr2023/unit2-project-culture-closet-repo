import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import DressCard from "../dresscard/DressCard";
import "./Wishlist.css";

function Wishlist({ user, onRemoveWishlist }) {
    const [wishlist, setWishlist] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        const fetchWishlist = async () => {
            if (!user) {
                setWishlist([]);
                setLoading(false);
                return;
            }
            try {
                const response = await fetch(
                    `http://localhost:8080/wishlists/user/${user.id}`
                );

                if (!response.ok) {
                    throw new Error("Unable to load your wishlist.");
                }

                const data = await response.json();
                console.log("Wishlist data:", JSON.stringify(data, null, 2));
                setWishlist(data);

            } catch (error) {
                console.error("Error fetching wishlist:", error);
                setError(error.message);
            } finally {
                setLoading(false);
            }
        };

        fetchWishlist();
    }, [user]);

    if (!user) {
        return (
            <p className="wishlist-status">
                Please <Link to="/login">login</Link> to view your wishlist.
            </p>
        );
    }

    if (loading) {
        return <p>Loading your wishlist...</p>;
    }

    if (error) {
        return <p>{error}</p>;
    }

    const handleRemoveFromWishlist = async (item) => {
        try {
            const response = await fetch(
                `http://localhost:8080/wishlists/${item.id}`,
                {
                    method: "DELETE",
                }
            );

            if (!response.ok) {
                throw new Error("Unable to remove dress from wishlist.");
            }

            setWishlist((prevWishlist) =>
                prevWishlist.filter((wishlistItem) => wishlistItem.id !== item.id)
            );
            onRemoveWishlist(item.donation.id);

        } catch (error) {
            console.error("Error removing wishlist item:", error);
            setError(error.message);
        }
    };
    return (
        <div className="wishlist-container">
            <h1>My Wishlist ❤️</h1>

            {wishlist.length === 0 ? (
                <h2>Your wishlist is empty.</h2>
            ) : (
                <div className="dresses-container">
                    {wishlist.map((item) => (
                        <div key={item.id}>
                            <DressCard dress={item.donation} />

                            {item.donation.archived && (
                                <p className="donation-removed">
                                    ⚠️ Donation Removed
                                </p>
                            )}

                            <button
                                onClick={() => handleRemoveFromWishlist(item)}
                            >
                                Remove from Wishlist
                            </button>
                        </div>
                    ))}
                </div>
            )}
        </div>
    );
}


export default Wishlist;