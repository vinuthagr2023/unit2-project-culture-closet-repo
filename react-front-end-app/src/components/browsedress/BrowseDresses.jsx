import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import Button from "../button/Button";
import "./BrowseDresses.css";
import DressCard from "../dresscard/DressCard";

function BrowseDresses({ dresses = [], user, requestedDresses = [], onRequestDress,
    requestError, wishlistIds, setWishlistIds }) {
    const isLoggedIn = Boolean(user);

    const [searchTerm, setSearchTerm] = useState("");
    const [selectedGender, setSelectedGender] = useState("all");
    const [selectedAge, setSelectedAge] = useState("all");
    const [loginWarning, setLoginWarning] = useState("");
    const [successMessage, setSuccessMessage] = useState("");
    const [requestedIds, setRequestedIds] = useState([]);
    //  const [wishlistIds, setWishlistIds] = useState([]);
    const [wishlistMessage, setWishlistMessage] = useState("");

    // Automatically clear warning whenever user logs in
    useEffect(() => {
        if (user) {
            setLoginWarning("");
        }
    }, [user]);

    // Load existing wishlist items for the logged-in user
    useEffect(() => {
        const fetchWishlistIds = async () => {
            if (!user) {
                setWishlistIds([]);
                return;
            }

            try {
                const response = await fetch(
                    `http://localhost:8080/wishlists/user/${user.id}`
                );

                if (!response.ok) {
                    throw new Error("Unable to load wishlist.");
                }

                const data = await response.json();

                setWishlistIds(
                    data.map((item) => String(item.donation.id))
                );
            } catch (error) {
                console.error("Error fetching wishlist:", error);
            }
        };

        fetchWishlistIds();
    }, [user, setWishlistIds]);

    const handleRequestClick = async (dress) => {
        // Optional check: ensure user is logged in
        if (!user) {
            setSuccessMessage("");
            setLoginWarning("Please log in first to request a dress!");
            return;
        }
        setLoginWarning("");

        if (typeof onRequestDress === "function") {
            const success = await onRequestDress(dress.id, user);

            if (success) {
                setRequestedIds((prev) => [...prev, dress.id]);

                setSuccessMessage({
                    dressId: dress.id,
                    message: `Request sent for: ${dress.itemName || dress.name || "this dress"}`
                });
            } else {
                setSuccessMessage(null);
            }
        }
    };

    const handleAddToWishlist = async (dress) => {
        if (!user) {
            setWishlistMessage("Please log in to add dresses to your wishlist.");
            return;
        }

        try {
            const response = await fetch(
                `http://localhost:8080/wishlists?userId=${user.id}&donationId=${dress.id}`,
                {
                    method: "POST"
                }
            );

            const message = await response.text();

            if (response.ok) {
                setWishlistIds((prev) => [...prev, dress.id]);
                setWishlistMessage(`${dress.itemName} added to your wishlist!`);
            } else {
                console.log("Wishlist error:", message);
                setWishlistMessage(message);
            }
        } catch (error) {
            console.error("Error adding to wishlist:", error);
            setWishlistMessage("Unable to add dress to wishlist.");
        }
    };

    const safeDresses = Array.isArray(dresses) ? dresses : [];

    const filteredDresses = safeDresses.filter((dress) => {
        if (!dress) return false;
        const name = dress.itemName ? dress.itemName.toLowerCase() : "";
        const style = dress.traditionStyle ? dress.traditionStyle.toLowerCase() : "";
        const gender = dress.gender ? dress.gender.toLowerCase() : "";
        const age = dress.age ? dress.age.toString().toLowerCase() : "";
        const search = searchTerm.toLowerCase().trim();

        // Text search matches Name, Style, or Age string
        const matchesSearch = name.includes(search) || style.includes(search);
        // Gender dropdown match
        const matchesGender = selectedGender === "all" || gender === selectedGender.toLowerCase();
        //Age Match
        const matchesAge = selectedAge === "all" || age === selectedAge.toLowerCase();

        return matchesSearch && matchesGender && matchesAge;
    });

    const handleRemoveWishlistId = (donationId) => {
        setWishlistIds((prev) =>
            prev.filter((id) => String(id) !== String(donationId))
        );
    };
    return (
        <div className="browse-container">
            <h1> Browse Cultural Outfits </h1>
            <h2>  Search Bar</h2>
            {/* Render Login Warning Banner */}
            {!user && loginWarning && (
                <div className="warning-banner" >
                    <span>{loginWarning} </span>
                    <Link
                        to="/login"
                        style={{ fontWeight: "bold", color: "#721c24", textDecoration: "underline" }}
                    >
                        Click here for Login
                    </Link>
                </div>
            )}

            {user && (
                <div className="req-link" style={{ marginBottom: "15px" }}>
                    <Link to="/my-requests">
                        View My Requested dresses
                    </Link>
                </div>
            )}

            {/* Filter Section */}
            <div className="filter-controls">
                <input
                    type="text"
                    placeholder="Search by name, stylee..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                />

                <select value={selectedGender}
                    onChange={(e) => setSelectedGender(e.target.value)}
                >
                    <option value="all">All Genders</option>
                    <option value="girl">Girl</option>
                    <option value="boy">Boy</option>
                </select>
                <select value={selectedAge} onChange={(e) => setSelectedAge(e.target.value)}>
                    <option value="all">All Ages</option>
                    <option value="0-2 years">0-2 years</option>
                    <option value="3-5 years">3-5 years</option>
                    <option value="6-8 years">6-8 years</option>
                    <option value="9-12 years">9-12 years</option>
                </select>
            </div>
            {wishlistMessage && (
                <p className="success-message">{wishlistMessage}</p>
            )}
            {filteredDresses.length === 0 ? (
                <h3>No dresses match your search .</h3>
            ) : (
                <div className="dresses-container">
                    {filteredDresses.map((dress, index) => {

                        // Check if item is already in requestedDresses
                        const isRequested = requestedDresses.some(
                            (item) => item && dress.id && item.id === dress.id
                        );
                        const donation = dress.donation ?? dress;
                        console.log(
                            "Dress:", donation.itemName,
                            "ID:", donation.id,
                            "Available:", donation.available
                        );
                        const isOwnDonation =
                            String(donation.donorId ?? donation.donor?.id) === String(user?.id);
                        // Check if dress is already in wishlist
                        const isWishlisted = wishlistIds.some(
                            (id) => String(id) === String(donation.id)
                        );
                        return (
                            <div key={dress.id}>

                                <DressCard dress={dress} />
                                {user && donation.available && !isOwnDonation && (
                                    <button
                                        type="button"
                                        className="add-wishlist-btn"
                                        onClick={() => handleAddToWishlist(donation)}
                                        disabled={isWishlisted}
                                    >
                                        {isWishlisted ? "❤️ Added" : "♡ Add to Wishlist"}
                                    </button>
                                )}

                                {dress.status === "ACCEPTED" || dress.isClaimed ? (
                                    <div style={{ color: "#d9534f", fontWeight: "bold", margin: "10px 0" }}>
                                        🔒 Claimed / Not Available
                                    </div>
                                ) : isRequested || dress.isRequested || dress.status === "Pending Pickup" ? (
                                    <div style={{ color: "#ffc107", fontWeight: "bold", margin: "10px 0" }}>
                                        ⏳ Pending Request
                                    </div>
                                ) : (
                                    <div style={{ margin: "10px 0" }}>
                                        <div style={{ color: "#28a745", fontWeight: "bold", marginBottom: "8px" }}>
                                            ✔ Available
                                        </div>
                                        {isLoggedIn ? (
                                            <>
                                                <Button
                                                    type="button"
                                                    className="request-dress-btn"
                                                    onClick={() => handleRequestClick(dress)}
                                                >
                                                    Request Dress
                                                </Button>
                                                {requestError?.dressId === dress.id ? (
                                                    <p className="error-message">{requestError.message}</p>
                                                ) : successMessage?.dressId === dress.id ? (
                                                    <p className="success-message">{successMessage.message}</p>
                                                ) : null}
                                            </>
                                        ) : (
                                            <Link to="/login" className="login-link">
                                                Login to Request
                                            </Link>
                                        )}
                                    </div>
                                )}




                            </div>
                        );
                    })}
                </div>
            )}
        </div>
    );
}

export default BrowseDresses;