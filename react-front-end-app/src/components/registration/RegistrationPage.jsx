import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import "./RegistrationPage.css";
import FormInput from "../forminput/FormInput";
import Button from "../button/Button";

function RegistrationPage({ onRegister }) {
    const [formData, setFormData] = useState({
        fullName: "",
        email: "",
        phoneNo: "",
        password: "",
    });

    const [errorMessage, setErrorMessage] = useState("");

    const navigate = useNavigate();

    // Update form data whenever the user changes an input.
    const handleChange = (e) => {
        const { name, value } = e.target;

        setFormData((prevData) => ({
            ...prevData,
            [name]: value,
        }));
    };

    // Validate registration details and submit the new user to the backend.
    const handleRegister = async (e) => {
        e.preventDefault();
        setErrorMessage("");

        const fullName = formData.fullName.trim();
        const email = formData.email.trim();
        const phoneNo = formData.phoneNo.trim();
        const password = formData.password;

        // Validate full name
        if (!fullName) {
            setErrorMessage("Please enter your full name.");
            return;
        }

        // Validate phone number
        if (!/^\d{10}$/.test(phoneNo)) {
            setErrorMessage("Phone number must contain exactly 10 digits.");
            return;
        }

        // Ensure the password is between 6 and 15 characters.
        if (password.length < 6 || password.length > 15) {
            setErrorMessage("Password must be between 6 and 15 characters.");
            return;
        }

        // Prepare the user details to send to the backend.
        const userData = {
            fullName,
            email,
            phoneNo,
            password,
        };

        // Send the registration details to the backend.
        try {
            const response = await fetch("http://localhost:8080/users", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
                body: JSON.stringify(userData),
            });

            const responseText = await response.text();

            let responseData = {};
            try {
                responseData = responseText
                    ? JSON.parse(responseText)
                    : {};
            } catch {
                responseData = { message: responseText };
            }

            if (!response.ok) {
                setErrorMessage(
                    responseData.message ||
                    responseData.error ||
                    "Registration failed. Please try again."
                );
                return;
            }

            // Log in the newly registered user and navigate to the home page.
            onRegister(responseData);
            setErrorMessage("Registration successful! Welcome to Cultural Closet!");
            navigate("/");

        } catch (error) {
            console.error("Registration error:", error);
            setErrorMessage("Unable to connect to the server. Please make sure the backend is running.");
        }
    };

    return (
        <div className="registration-container">
            <h2>Create Your Account</h2>

            <form onSubmit={handleRegister}>
                {errorMessage && (
                    <p className="error-message">
                        {errorMessage}
                    </p>
                )}
                <FormInput
                    label="Full Name:"
                    type="text"
                    name="fullName"
                    value={formData.fullName}
                    onChange={handleChange}
                    placeholder="Enter your full name"
                    required
                />
                <FormInput
                    label="Email:"
                    type="email"
                    name="email"
                    value={formData.email}
                    onChange={handleChange}
                    placeholder="Enter your email"
                    required
                />
                <FormInput
                    label="Phone Number:"
                    type="tel"
                    name="phoneNo"
                    value={formData.phoneNo}
                    onChange={(e) => {
                        const value = e.target.value;

                        if (/^\d{0,10}$/.test(value)) {
                            handleChange(e);
                        }
                    }}
                    placeholder="Enter your phone number"
                    maxLength={10}
                    pattern="[0-9]{10}"
                    title="Please enter 10 digit phone no"
                    required
                />

                <FormInput
                    label="Password:"
                    type="password"
                    name="password"
                    value={formData.password}
                    onChange={handleChange}
                    placeholder="Create a password"
                    minLength={6}
                    maxLength={15}
                    required
                />

                <Button type="submit" className="register-button" >
                    Sign Up
                </Button>

            </form>

            <p>
                Already have an account?{" "}
                <Link to="/login">Login</Link>
            </p>
        </div>
    );

}
export default RegistrationPage;