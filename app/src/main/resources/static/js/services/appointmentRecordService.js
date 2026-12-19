// appointmentRecordService.js

import { API_BASE_URL } from "../config/config.js";

const APPOINTMENT_API = `${API_BASE_URL}/appointments`;

/*
 * Get all appointments for a doctor
 * Filters by date and optionally by patient name.
 */
export async function getAllAppointments(date, patientName, token) {

    const name = patientName && patientName.trim() !== ""
        ? patientName
        : "null";

    const response = await fetch(
        `${APPOINTMENT_API}/${encodeURIComponent(date)}/${encodeURIComponent(name)}/${encodeURIComponent(token)}`
    );

    if (!response.ok) {
        throw new Error(
            `Failed to fetch appointments: HTTP ${response.status}`
        );
    }

    const data = await response.json();

    return data.appointments || [];
}

/*
 * Book a new appointment
 */
export async function bookAppointment(appointment, token) {

    try {

        const response = await fetch(
            `${APPOINTMENT_API}/${encodeURIComponent(token)}`,
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(appointment)
            }
        );

        const data = await response.json();

        return {
            success: response.ok,
            message: data.message || "Something went wrong"
        };

    } catch (error) {

        console.error(
            "Error while booking appointment:",
            error
        );

        return {
            success: false,
            message: "Network error. Please try again later."
        };
    }
}

/*
 * Update an existing appointment
 */
export async function updateAppointment(appointment, token) {

    try {

        const response = await fetch(
            `${APPOINTMENT_API}/${encodeURIComponent(token)}`,
            {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(appointment)
            }
        );

        const data = await response.json();

        return {
            success: response.ok,
            message: data.message || "Something went wrong"
        };

    } catch (error) {

        console.error(
            "Error while updating appointment:",
            error
        );

        return {
            success: false,
            message: "Network error. Please try again later."
        };
    }
}
