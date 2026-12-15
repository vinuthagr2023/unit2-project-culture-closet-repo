import { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";

import "./AddDress.css";
import DressCard from "../dresscard/DressCard";
import Button from "../button/Button";


function AddDress({ onAddDress, onDeleteDress, onUpdateDress, user, dresses }) {
    console.log("Current user value:", user, "Type:", typeof user);
    const [showForm, setShowForm] = useState(false);
    const [successMessage, setSuccessMessage] = useState("");
    const [loginWarning, setLoginWarning] = useState("");
    const [errorMessage, setErrorMessage] = useState("");
    const [deleteMessage, setDeleteMessage] = useState("");
    const [editingDressId, setEditingDressId] = useState(null);

    const [donationRequests, setDonationRequests] = useState([]);
    const [selectedRequest, setSelectedRequest] = useState(null);
    const [pickupDate, setPickupDate] = useState("");
    const [pickupDetails, setPickupDetails] = useState("");
    const [savingDecision, setSavingDecision] = useState(false);



    const currentUsername = user?.fullName;

    console.log("Current username:", currentUsername);
    console.log("Donation details:", JSON.stringify(dresses, null, 2));
    const useDresses = dresses.filter(
        (dress) => dress.donor === currentUsername
    );

    const [formData, setFormData] = useState({
        itemName: '',
        traditionStyle: '',
        gender: "",
        age: '',
        size: '',
        condition: '',
        imageFile: null,
    });


    // Clear all local states when the user logs out
    useEffect(() => {
        if (user) {
            setShowForm(false);
            setLoginWarning("");
        }
        else {
            setSuccessMessage("");
            setDeleteMessage("");
            setLoginWarning(user ? "Only registered donors can post dresses." : "");
            setErrorMessage("");
            setShowForm(false);
        }
    }, [user]);

    useEffect(() => {
        if (!user?.id) {
            setDonationRequests([]);
            return;
        }

        const fetchRequests = async () => {
            try {
                const response = await fetch("http://localhost:8080/requests");

                if (!response.ok) {
                    throw new Error("Unable to fetch donation requests.");
                }

                const data = await response.json();
                setDonationRequests(data);

            } catch (error) {
                console.error("Error fetching requests:", error);
            }
        };

        fetchRequests();
    }, [user?.id]);

    const isFormValid = Boolean(
        formData.itemName.trim() &&
        formData.traditionStyle.trim() &&
        formData.gender.trim() &&
        formData.age.trim() &&
        formData.size.trim() &&
        formData.condition.trim() &&
        (editingDressId !== null || formData.imageFile)
    );

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData((prevData) => ({
            ...prevData,
            [name]: value,
        }));
    };

    const handleShowForm = () => {
        if (!user) {
            setLoginWarning("Please login to add a dress!");
            return;
        }
        setLoginWarning("");
        setShowForm(true);
        setSuccessMessage("");
        setErrorMessage("");
        setDeleteMessage("");
        //setLastAddedDress(null);

    };

    const handleEditDress = (dress) => {
        setEditingDressId(dress.id);

        setFormData({
            itemName: dress.itemName || "",
            traditionStyle: dress.cultureTradition || dress.traditionStyle || "",
            gender: dress.gender || "",
            age: dress.age || "",
            size: dress.size || "",
            condition: dress.condition || "",
            imageFile: null
        });

        setShowForm(true);
        document.getElementById("dressForm").scrollIntoView({
            behavior: "smooth"
        });
        setErrorMessage("");
        setSuccessMessage("");
        setDeleteMessage("");
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!isFormValid) {
            setErrorMessage("Please fill out all fields and select a photo before submitting.");
            return;
        }
        const itemNameTrimmed = formData.itemName.trim();
        const styleTrimmed = formData.traditionStyle.trim();
        const textOnlyPattern = /^[a-zA-Z\s]+$/;

        // Validate Item Name (no numbers)
        if (!textOnlyPattern.test(itemNameTrimmed)) {
            setErrorMessage("Item Name should only contain letters and spaces (no numbers).");
            return;
        }

        // Validate Culture Style (no numbers)
        if (!textOnlyPattern.test(styleTrimmed)) {
            setErrorMessage("Culture Style should only contain letters and spaces (no numbers).");
            return;
        }

        if (!user?.id) {
            setErrorMessage("Please login before adding a dress.");
            return;
        }
        // const assignedDonor = user?.username || user?.name || user?.email || (typeof user === 'string' ? user : "User");
        try {

            const donationData = {
                itemName: itemNameTrimmed,
                cultureTradition: styleTrimmed,
                gender: formData.gender,
                age: formData.age,
                size: formData.size.trim(),
                condition: formData.condition.trim(),
                available: true,
                donor: { id: user.id }
            };
            const formDataToSend = new FormData();

            formDataToSend.append(
                "donation",
                new Blob([JSON.stringify(donationData)], {
                    type: "application/json"
                })
            );

            if (formData.imageFile) {
                formDataToSend.append("image", formData.imageFile);
            }

            const isEditing = editingDressId !== null;

            const response = await fetch(
                isEditing
                    ? `http://localhost:8080/donations/${editingDressId}`
                    : "http://localhost:8080/donations",
                {
                    method: isEditing ? "PUT" : "POST",
                    body: formDataToSend
                }
            );

            const responseData = await response.json();

            if (!response.ok) {
                throw new Error("Failed to add donation");
            }

            const updatedDress = {
                ...responseData,
                traditionStyle: responseData.cultureTradition,
                donor: user.fullName,
                isRequested: false
            };

            if (editingDressId !== null) {
                if (typeof onUpdateDress === "function") {
                    onUpdateDress(updatedDress.id, updatedDress);
                }
            } else {
                if (typeof onAddDress === "function") {
                    onAddDress(updatedDress);
                }
            }

            setSuccessMessage(
                isEditing
                    ? "Dress updated successfully!"
                    : "Dress added successfully!"
            );
            setErrorMessage("");
            setDeleteMessage("");

            //Reset form
            setFormData({
                itemName: "",
                traditionStyle: "",
                gender: "",
                age: "",
                size: "",
                condition: '',
                imageFile: null,
            });

            setEditingDressId(null);
            setShowForm(false);
        } catch (error) {
            console.error("Error adding dress:", error);
            setErrorMessage("Unable to connect to the server. Please make sure the backend is running.");
        }
    };

    const handleDeleteDress = (idToDelete) => {
        const itemToRemove = dresses.find((dress) => dress.id === idToDelete);
        const deletedName = itemToRemove ? itemToRemove.itemName : "Dress";

        // Show deletion message and clear other status messages
        setDeleteMessage(`"${deletedName}" deleted successfully.`);
        setSuccessMessage("");
        setErrorMessage("");

        if (typeof onDeleteDress === "function") {
            onDeleteDress(idToDelete);
        }
    };

    const handleAcceptClick = (dress) => {
        const request = donationRequests.find(
            (req) =>
                String(req.donationId) === String(dress.id) &&
                req.status === "PENDING"
        );

        if (!request) {
            setErrorMessage("Pending request not found.");
            return;
        }

        setSelectedRequest(request);
        setPickupDate("");
        setPickupDetails("");
        setErrorMessage("");
    };


    const handleRejectRequest = async (request, dress) => {
        try {
            setSavingDecision(true);

            const response = await fetch(
                `http://localhost:8080/requests/${request.id}/status`,
                {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        userId: user.id,
                        status: "REJECTED"
                    })
                }
            );

            if (!response.ok) {
                throw new Error(await response.text());
            }

            setDonationRequests((prev) =>
                prev.map((req) =>
                    req.id === request.id
                        ? { ...req, status: "REJECTED" }
                        : req
                )
            );

            if (typeof onUpdateDress === "function") {
                onUpdateDress(dress.id, {
                    available: true,
                    isRequested: false,
                    isClaimed: false,
                    status: "REJECTED",
                    requestedBy: null
                });
            }

            setSuccessMessage("Request rejected successfully!");
            setErrorMessage("");
            setSelectedRequest(null);

        } catch (error) {
            console.error("Error rejecting request:", error);
            setErrorMessage(error.message || "Unable to reject request.");
        } finally {
            setSavingDecision(false);
        }
    };


    const handleAcceptSubmit = async (e) => {
        e.preventDefault();

        if (!pickupDate || !pickupDetails.trim()) {
            setErrorMessage("Please enter the pickup date and details.");
            return;
        }

        try {
            setSavingDecision(true);

            const response = await fetch(
                `http://localhost:8080/requests/${selectedRequest.id}/status`,
                {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        userId: user.id,
                        status: "ACCEPTED",
                        pickupDate: pickupDate,
                        pickupDetails: pickupDetails.trim()
                    })
                }
            );

            if (!response.ok) {
                throw new Error(await response.text());
            }

            setDonationRequests((prev) =>
                prev.map((req) =>
                    req.id === selectedRequest.id
                        ? {
                            ...req,
                            status: "ACCEPTED",
                            pickupDate,
                            pickupDetails: pickupDetails.trim()
                        }
                        : req
                )
            );

            if (typeof onUpdateDress === "function") {
                onUpdateDress(selectedRequest.donationId, {
                    available: false,
                    isRequested: true,
                    isClaimed: true,
                    status: "ACCEPTED"
                });
            }

            setSelectedRequest(null);
            setSuccessMessage("Request accepted successfully!");
            setErrorMessage("");

        } catch (error) {
            console.error("Error accepting request:", error);
            setErrorMessage(error.message || "Unable to accept request.");
        } finally {
            setSavingDecision(false);
        }
    };

    return (
        <div className="add-dress-container">
            <h2> Donate Dresses </h2>
            {loginWarning && (
                <p>{loginWarning}
                    <Link to="/login">Click here to Login</Link>
                </p>
            )}
            {errorMessage && (
                <p className="error-banner">{errorMessage}</p>
            )}
            {successMessage && (
                <p style={{ color: "green", fontWeight: "bold" }}>{successMessage}</p>
            )}
            {deleteMessage && (
                <p className="delete-banner">
                    {deleteMessage}
                </p>
            )}
            {!showForm && (
                <button onClick={handleShowForm} className="add-btn">
                    {dresses.length > 0 ? "Add more dress" : "Add Dress"}
                </button>
            )}

            {showForm && (
                <form id="dressForm" onSubmit={handleSubmit} className="add-dress-form">
                    <h3>Fill Dress Details</h3>
                    {/* Inline Validation Error Banner */}

                    <label>Item Name:
                        <input type="text" name="itemName" value={formData.itemName} onChange={handleChange}
                            required />
                    </label>
                    <label>Culture Style:
                        <input type="text" name="traditionStyle" value={formData.traditionStyle} onChange={handleChange}
                            required />
                    </label>
                    <label>Gender:
                        <select name="gender" value={formData.gender} onChange={handleChange} required>
                            <option value="" disabled>Select Gender</option>
                            <option value="girl">Girl</option>
                            <option value="boy">Boy</option>
                        </select><br />
                    </label>
                    <label>Age:
                        <select name="age" value={formData.age} onChange={handleChange} required>
                            <option value="all">All Ages</option>
                            <option value="0-2 years">0-2 years</option>
                            <option value="3-5 years">3-5 years</option>
                            <option value="6-8 years">6-8 years</option>
                            <option value="9-12 years">9-12 years</option>
                        </select><br />
                    </label>
                    <label>Size:
                        <input type="text" name="size" value={formData.size} onChange={handleChange}
                            required /><br />
                    </label>
                    <label>Codition:
                        <input type="text" name="condition" value={formData.condition} onChange={handleChange}
                            required /><br />
                    </label>
                    <label>Photo:
                        <input type="file" accept="image/*" onChange={(e) => {
                            const file = e.target.files[0];
                            if (file) {
                                setFormData((prev) => ({
                                    ...prev,
                                    imageFile: file,
                                }));

                                setErrorMessage("");
                            }
                        }}
                        />

                    </label><br />

                    <button type="submit" >
                        {editingDressId !== null ? "Update Dress" : "Submit Dress"}
                    </button>
                    <button type="button" onClick={() => setShowForm(false)}>
                        Cancel
                    </button>
                </form>

            )}
            {useDresses.length > 0 && (
                <div className="added-dresses-section">
                    <h3>Your Added Dresses ({useDresses.length})</h3>
                    {useDresses.map((dress) => {
                        const pendingRequest = donationRequests.find(
                            (request) =>
                                String(request.donationId) === String(dress.id) &&
                                request.status === "PENDING"
                        );

                        const acceptedRequest = donationRequests.find(
                            (request) =>
                                String(request.donationId) === String(dress.id) &&
                                request.status === "ACCEPTED"
                        );
                        return (
                            <div className="dress-preview-card" key={dress.id}>
                                <DressCard dress={dress} />
                                {pendingRequest ? (
                                    <div style={{ margin: "10px 0" }}>
                                        <div style={{ color: "#d9534f", fontWeight: "bold" }}>
                                            🔔 Requested by {pendingRequest.requesterName || "a user"}!
                                        </div>

                                        <button
                                            type="button"
                                            onClick={() => handleAcceptClick(dress)}
                                            style={{ backgroundColor: "#28a745", color: "white" }}
                                        >
                                            Accept
                                        </button>

                                        <button
                                            type="button"
                                            onClick={() => handleRejectRequest(pendingRequest, dress)}
                                            style={{ backgroundColor: "#d9534f", color: "white" }}
                                        >
                                            Decline
                                        </button>
                                    </div>
                                ) : acceptedRequest ? (
                                    <div style={{ color: "#007bff", fontWeight: "bold" }}>
                                        🎉 Accepted / Claimed Successfully
                                    </div>
                                ) : dress.available ? (
                                    <div style={{ color: "#28a745", fontWeight: "bold" }}>
                                        ✔ Available
                                    </div>
                                ) : (
                                    <div style={{ color: "#d9534f", fontWeight: "bold" }}>
                                        ❌  No Longer Available
                                    </div>
                                )}

                                {selectedRequest &&
                                    String(selectedRequest.donationId) === String(dress.id) && (
                                        <form onSubmit={handleAcceptSubmit}>
                                            <label style={{
                                                display: "block",
                                                fontSize: "18px",
                                                fontWeight: "600",
                                                color: "#e3122e"
                                            }}>
                                                Pickup Date:
                                                <input
                                                    type="date"
                                                    value={pickupDate}
                                                    min={new Date().toLocaleDateString("en-CA")}
                                                    onChange={(e) => setPickupDate(e.target.value)}
                                                    required
                                                />
                                            </label>

                                            <label style={{
                                                display: "block",
                                                fontSize: "18px",
                                                fontWeight: "600",
                                                color: "#e3122e"
                                            }}>
                                                Pickup Details:
                                                <textarea
                                                    value={pickupDetails}
                                                    onChange={(e) => setPickupDetails(e.target.value)}
                                                    placeholder="Enter pickup location and time"
                                                    required
                                                />
                                            </label>

                                            <button type="submit" disabled={savingDecision}>
                                                {savingDecision ? "Saving..." : "Confirm Acceptance"}
                                            </button>

                                            <button
                                                type="button"
                                                onClick={() => setSelectedRequest(null)}
                                            >
                                                Cancel
                                            </button>
                                        </form>
                                    )}

                                {!pendingRequest && dress.available && (
                                    <Button
                                        type="button"
                                        onClick={() => handleEditDress(dress)}
                                    >
                                        Edit
                                    </Button>
                                )}

                                <button
                                    className="delete-card-btn"
                                    onClick={() => handleDeleteDress(dress.id)}
                                >
                                    Delete
                                </button>

                            </div>
                        );
                    })}
                </div>
            )}
        </div>
    );
}

export default AddDress;