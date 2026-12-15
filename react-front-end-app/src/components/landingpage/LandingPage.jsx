import { useLocation } from "react-router-dom";
import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import "./LandingPage.css";

function LandingPage({ isLoggedIn = false, username = "" }) {

    const location = useLocation();
    const [loginMessage, setLoginMessage] = useState(location.state?.loginSuccess || "");

    // Clear the login message automatically after 4 seconds.
    useEffect(() => {
        if (loginMessage) {
            const timer = setTimeout(() => {
                setLoginMessage("");
            }, 4000);

            return () => clearTimeout(timer);
        }
    }, [loginMessage]);
    return (
        <div className="landing-page">
            {loginMessage && (
                <p className="success-message">
                    {loginMessage}
                </p>
            )}
            <section>
                <div className="slogan">
                    <h2>----- Share your heritage ------ </h2>
                </div>

                <div className="categeries">
                    <Link to={isLoggedIn ? "/add-dress" : "/login"} className="donate">
                        Donate dresses
                    </Link>
                    <Link to={isLoggedIn ? "/browse-dresses" : "/login"} className="find">
                        Find and Request Dress
                    </Link>
                </div>

                <div className="images">

                    <img src="closet_dress1.jpg" alt="closet_dress1" />
                    <img src="closet.jpg" alt="closet" />
                    <img src="closet_dress2.jpg" alt="closet_dress2" />

                </div>
            </section>
            <div>
                <p className="connect-family">Connect families to pass down and share traditional children cloths</p>
            </div>

        </div>

    );
}

export default LandingPage;