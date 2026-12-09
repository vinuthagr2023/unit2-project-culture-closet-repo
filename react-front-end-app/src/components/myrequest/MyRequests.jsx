import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import "./MyRequests.css";

function MyRequests({ user, dresses = [] }) {

    const [myRequests, setMyRequests] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [successMessage, setSuccessMessage] = useState("");

    useEffect(() => {
        if (!user?.id) {
            setMyRequests([]);
            return;
        }

        const fetchMyRequests = async () => {
            setLoading(true);
            setError("");

            try {
                const response = await fetch(
                    `http://localhost:8080/requests/requester/${user.id}`
                );

                if (!response.ok) {
                    throw new Error("Unable to load your requests.");
                }

                const data = await response.json();
                setMyRequests(data);
            } catch (error) {
                console.error("Error fetching requests:", error);
                setError(error.message);
            } finally {
                setLoading(false);
            }
        };

        fetchMyRequests();
    }, [user?.id]);


    const handleDeleteRequest = async (requestId) => {
        const confirmDelete = window.confirm(
            "Are you sure you want to delete this rejected request?"
        );

        if (!confirmDelete) return;

        try {
            const response = await fetch(
                `http://localhost:8080/requests/${requestId}?requesterId=${user.id}`,
                {
                    method: "DELETE"
                }
            );

            if (!response.ok) {
                throw new Error(await response.text());
            }

            // Remove the deleted request from the page
            setMyRequests((prevRequests) =>
                prevRequests.filter(
                    (request) => request.id !== requestId
                )
            );

            setSuccessMessage("Rejected request deleted successfully!");
            setError("");

        } catch (error) {
            console.error("Error deleting request:", error);
            setError(error.message || "Unable to delete request.");
        }
    };

    if (!user) {
        return (
            <div className="my-request-container">
                <h2>My Requested Outfits</h2>
                <p id="log-req">
                    Please log in to view your requested dresses.
                </p>
                <Link to="/login">
                    Click here for User Login
                </Link>
            </div>
        );
    }

    return (
        <div className="my-request-container">
            <h2>My Requested Dress Details</h2>

            {loading && <p>Loading your requests...</p>}
            {error && <p>{error}</p>}
            {successMessage && (
                <p style={{ color: "green" }}>{successMessage}</p>
            )}

            {!loading && !error && myRequests.length === 0 ? (
                <div className="not-req">
                    <p>You have not requested any dresses yet.</p>
                    <Link
                        to="/browse-dresses"
                        style={{
                            fontWeight: "bold",
                            color: "#0d6efd",
                            textDecoration: "underline"
                        }}
                    >
                        Browse Dresses
                    </Link>
                </div>
            ) : !loading && !error ? (
                <div className="dress-container">
                    {myRequests.map((request) => {
                        const liveDress = dresses.find(
                            (dress) =>
                                String(dress.id) === String(request.donationId)
                        ) || {};

                        return (
                            <div key={request.id} className="dress-card">
                                {(request.imageUrl || liveDress?.imageUrl || liveDress?.image) ? (
                                    <img
                                        src={request.imageUrl || liveDress?.imageUrl || liveDress?.image}
                                        alt={request.itemName || "Dress"}
                                    />
                                ) : (
                                    <span>No Image Provided</span>
                                )}

                                <h3> {request.itemName || liveDress.itemName || "Unnamed Item"} </h3>
                                <p><strong>Status</strong> {" "} {request.status}</p>
                                {request.status === "ACCEPTED" && (
                                    <>
                                        <p>
                                            <strong>Pickup Date:</strong>{" "}
                                            {request.pickupDate || "Not provided"}
                                        </p>

                                        <p>
                                            <strong>Pickup Details:</strong>{" "}
                                            {request.pickupDetails || "Not provided"}
                                        </p>
                                    </>
                                )}

                                {request.status === "PENDING" && (
                                    <p>Waiting for the donor to respond.</p>
                                )}

                                {request.status === "REJECTED" && (
                                    <>
                                        <p>
                                            Sorry, the donor has declined this request.
                                        </p>

                                        <button
                                            className="delete-request-btn"
                                            onClick={() => handleDeleteRequest(request.id)}
                                        >
                                            Delete Request
                                        </button>
                                    </>
                                )}
                            </div>
                        );
                    })}
                </div>
            ) : null}
        </div>
    );
}

export default MyRequests;