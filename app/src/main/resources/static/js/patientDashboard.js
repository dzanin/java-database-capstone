import { getDoctors, filterDoctors }
from "./services/doctorServices.js";

import { openModal }
from "./components/modals.js";

import { createDoctorCard }
from "./components/doctorCard.js";

import {
    patientSignup,
    patientLogin
}
from "./services/patientServices.js";

/*
 * Initial Page Load
 */
document.addEventListener(
    "DOMContentLoaded",
    () => {

        loadDoctorCards();

        const signupBtn =
            document.getElementById(
                "patientSignup"
            );

        if (signupBtn) {

            signupBtn.addEventListener(
                "click",
                () => openModal("patientSignup")
            );
        }

        const loginBtn =
            document.getElementById(
                "patientLogin"
            );

        if (loginBtn) {

            loginBtn.addEventListener(
                "click",
                () => openModal("patientLogin")
            );
        }
    }
);

/*
 * Load Doctors
 */
function loadDoctorCards() {

    getDoctors()
        .then(doctors => {

            const contentDiv =
                document.getElementById(
                    "content"
                );

            contentDiv.innerHTML = "";

            doctors.forEach(
                doctor => {

                    const card =
                        createDoctorCard(
                            doctor
                        );

                    contentDiv.appendChild(
                        card
                    );
                }
            );
        })
        .catch(error => {

            console.error(
                "Failed to load doctors:",
                error
            );
        });
}

/*
 * Search & Filters
 */
document
    .getElementById("searchBar")
    ?.addEventListener(
        "input",
        filterDoctorsOnChange
    );

document
    .getElementById("filterTime")
    ?.addEventListener(
        "change",
        filterDoctorsOnChange
    );

document
    .getElementById("filterSpecialty")
    ?.addEventListener(
        "change",
        filterDoctorsOnChange
    );

function filterDoctorsOnChange() {

    const searchBar =
        document.getElementById(
            "searchBar"
        ).value.trim();

    const filterTime =
        document.getElementById(
            "filterTime"
        ).value;

    const filterSpecialty =
        document.getElementById(
            "filterSpecialty"
        ).value;

    const name =
        searchBar.length > 0
            ? searchBar
            : null;

    const time =
        filterTime.length > 0
            ? filterTime
            : null;

    const specialty =
        filterSpecialty.length > 0
            ? filterSpecialty
            : null;

    filterDoctors(
        name,
        time,
        specialty
    )
        .then(response => {

            const doctors =
                response.doctors;

            const contentDiv =
                document.getElementById(
                    "content"
                );

            contentDiv.innerHTML = "";

            if (
                doctors.length > 0
            ) {

                doctors.forEach(
                    doctor => {

                        const card =
                            createDoctorCard(
                                doctor
                            );

                        contentDiv.appendChild(
                            card
                        );
                    }
                );

            } else {

                contentDiv.innerHTML =
                    "<p>No doctors found with the given filters.</p>";
            }
        })
        .catch(error => {

            console.error(error);

            alert(
                "Unable to filter doctors."
            );
        });
}

/*
 * Patient Signup
 */
window.signupPatient =
async function () {

    try {

        const data = {

            name:
                document.getElementById(
                    "name"
                ).value,

            email:
                document.getElementById(
                    "email"
                ).value,

            password:
                document.getElementById(
                    "password"
                ).value,

            phone:
                document.getElementById(
                    "phone"
                ).value,

            address:
                document.getElementById(
                    "address"
                ).value
        };

        const {
            success,
            message
        } =
            await patientSignup(
                data
            );

        if (success) {

            alert(message);

            document.getElementById(
                "modal"
            ).style.display =
                "none";

            window.location.reload();

        } else {

            alert(message);
        }

    } catch (error) {

        console.error(error);

        alert(
            "Signup failed."
        );
    }
};

/*
 * Patient Login
 */
window.loginPatient =
async function () {

    try {

        const data = {

            email:
                document.getElementById(
                    "email"
                ).value,

            password:
                document.getElementById(
                    "password"
                ).value
        };

        const response =
            await patientLogin(
                data
            );

        if (response.ok) {

            const result =
                await response.json();

            localStorage.setItem(
                "token",
                result.token
            );

            selectRole(
                "loggedPatient"
            );

            window.location.href =
                "/pages/loggedPatientDashboard.html";

        } else {

            alert(
                "❌ Invalid credentials!"
            );
        }

    } catch (error) {

        console.error(error);

        alert(
            "❌ Failed to login."
        );
    }
};
