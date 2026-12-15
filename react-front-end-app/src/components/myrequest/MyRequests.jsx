import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import "./MyRequests.css";

function MyRequests({ user, dresses = [] }) {

    const [myRequests, setMyRequests] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [successMessage, setSuccessMessage] = useState("");

    const [confirmDeleteId, setConfirmDeleteId] = useState(null);

    // Fetch the logged-in user's requests and update the request list.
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


    //// Delete a rejected or removed donation request
    const handleDeleteRequest = async (requestId) => {

        setSuccessMessage("");
        setError("");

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

            // Remove confirmation message after successful deletion
            setConfirmDeleteId(null);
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

    // Allow the requester to mark an accepted dress as received.
    const handleMarkAsReceived = async (requestId) => {
        setSuccessMessage("");
        setError("");
        try {
            
            const response = await fetch(
                `http://localhost:8080/requests/${requestId}/complete?requesterId=${user.id}`,
                {
                    method: "PUT"
                }
            );

            if (!response.ok) {
                throw new Error(await response.text());
            }

            // Remove completed request from the active list
            setMyRequests((prevRequests) =>
                prevRequests.map((request) =>
                    request.id === requestId
                        ? { ...request, status: "COMPLETED" }
                        : request
                )
            );
            setSuccessMessage("Dress marked as received successfully!");

        } catch (error) {
            console.error("Error completing request:", error);
            setError(error.message || "Unable to mark dress as received.");
        }
    };

    // Remove a completed request from the user's request history.
    const handleRemoveCompletedRequest = async (requestId) => {
        setSuccessMessage("");
        setError("");
        try {
            const response = await fetch(
                `http://localhost:8080/requests/${requestId}/hide?requesterId=${user.id}`,
                {
                    method: "PUT"
                }
            );

            if (!response.ok) {
                throw new Error("Unable to remove completed request.");
            }

            setMyRequests((prevRequests) =>
                prevRequests.filter(
                    (request) => request.id !== requestId
                )
            );
            setSuccessMessage("Completed request deleted successfully!");
            setError("");

        } catch (error) {
            setError(error.message);
        }
    };
    if (!user) {
        return (
            <div className="my-request-container">
                <h2>My Requested Outfits</h2>
                <p id="log-req">
                    Please log in to view your requested dresses.
                </p>
                <Link to="/login" className="login">
                    Click here for User Login
                </Link>
            </div>
        );
    }

    return (
        <div className="my-request-container">
            <h2>My Requested Dress Details</h2>

            {loading && <p>Loading your requests...</p>}
            {error && <p className="error-message">{error}</p>}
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

                                        <button
                                            className="received-btn"
                                            onClick={() => handleMarkAsReceived(request.id)}
                                        >
                                            Mark as Received
                                        </button>
                                    </>
                                )}

                                {request.status === "COMPLETED" && (
                                    <button
                                        type="button"
                                        className="delete-request-btn"
                                        onClick={() => handleRemoveCompletedRequest(request.id)}
                                    >
                                        Remove from My Requests
                                    </button>
                                )}

                                {request.status === "PENDING" && (
                                    <p className="waiting">Waiting for the donor to respond.</p>
                                )}

                                {request.status === "DONATION_REMOVED" && (
                                    <>
                                        <div className="donation-removed-message">
                                            <p style={{ color: "red" }}>
                                                This donation is no longer available because the donor removed it.
                                            </p>
                                        </div>

                                        {confirmDeleteId === request.id ? (
                                            <div className="delete-confirmation">
                                                <p>Are you sure you want to delete this request?</p>

                                                <button
                                                    className="delete-request-btn"
                                                    onClick={() => handleDeleteRequest(request.id)}
                                                >
                                                    Yes, Delete
                                                </button>

                                                <button
                                                    type="button"
                                                    onClick={() => setConfirmDeleteId(null)}
                                                >
                                                    Cancel
                                                </button>
                                            </div>
                                        ) : (
                                            <button
                                                className="delete-request-btn"
                                                onClick={() => setConfirmDeleteId(request.id)}
                                            >
                                                Delete Request
                                            </button>
                                        )}
                                    </>
                                )}

                                {request.status === "REJECTED" && (
                                    <>
                                        <p className="declined">
                                            Sorry, the donor has declined this request.
                                        </p>

                                        {confirmDeleteId === request.id ? (
                                            <div className="delete-confirmation">
                                                <p>Are you sure you want to delete this rejected request?</p>

                                                <button
                                                    className="delete-request-btn"
                                                    onClick={() => handleDeleteRequest(request.id)}
                                                >
                                                    Yes, Delete
                                                </button>

                                                <button
                                                    type="button"
                                                    onClick={() => setConfirmDeleteId(null)}
                                                >
                                                    Cancel
                                                </button>
                                            </div>
                                        ) : (
                                            <button
                                                className="delete-request-btn"
                                                onClick={() => setConfirmDeleteId(request.id)}
                                            >
                                                Delete Request
                                            </button>
                                        )}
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