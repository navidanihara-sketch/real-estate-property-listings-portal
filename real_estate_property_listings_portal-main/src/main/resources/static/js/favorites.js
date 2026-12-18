(() => {
    "use strict";

    const buttons = [...document.querySelectorAll("[data-add-favorite]")];

    if (buttons.length === 0) return;

    const csrfToken =
        document.querySelector('meta[name="_csrf"]')?.content;

    const csrfHeader =
        document.querySelector('meta[name="_csrf_header"]')?.content;

    // Maps each property ID to its saved favorite record ID.
    const favorites = new Map();

    function messageFor(button) {
        return button.closest(".favorite-controls")
            .querySelector("[data-favorite-message]");
    }

    function refreshButton(button) {
        const saved = favorites.has(button.dataset.propertyId);

        button.textContent = saved
            ? "♥ Remove from favorites"
            : "♡ Add to favorites";

        button.disabled = false;
    }

    async function request(url, method = "GET", values = null) {
        const headers = { Accept: "application/json" };

        if (method !== "GET") {
            if (!csrfToken || !csrfHeader) {
                throw new Error(
                    "Please reload the page and sign in again."
                );
            }

            headers[csrfHeader] = csrfToken;
        }

        if (values !== null) {
            headers["Content-Type"] =
                "application/x-www-form-urlencoded;charset=UTF-8";
        }

        const response = await fetch(url, {
            method,
            credentials: "same-origin",
            headers,
            body: values === null
                ? undefined
                : new URLSearchParams(values).toString()
        });

        if (response.redirected) {
            throw new Error(
                "Your session may have expired. Sign in again."
            );
        }

        if (response.status === 204) return null;

        const contentType =
            response.headers.get("content-type") || "";

        const result = contentType.includes("json")
            ? await response.json()
            : null;

        if (!response.ok) {
            const fallback = response.status === 403
                ? "Please reload the page and sign in again."
                : "The request failed. Please try again.";

            const error = new Error(result?.message || fallback);
            error.status = response.status;
            throw error;
        }

        if (result === null) {
            throw new Error(
                "Unexpected response. Please reload the page."
            );
        }

        return result;
    }

    async function loadFavorites() {
        const savedFavorites = await request(buttons[0].dataset.api);

        if (!Array.isArray(savedFavorites)) {
            throw new Error("Could not read your favorites.");
        }

        favorites.clear();

        for (const favorite of savedFavorites) {
            favorites.set(
                String(favorite.propertyId),
                favorite.favoriteId
            );
        }
    }

    buttons.forEach(button => {
        button.addEventListener("click", async () => {
            const propertyId = button.dataset.propertyId;
            const favoriteId = favorites.get(propertyId);
            const removing = favorites.has(propertyId);
            const message = messageFor(button);

            button.disabled = true;
            button.textContent = removing ? "Removing…" : "Saving…";
            message.textContent = "";

            try {
                if (removing) {
                    await request(
                        button.dataset.api + "/delete/" + favoriteId,
                        "DELETE"
                    );

                    favorites.delete(propertyId);
                    message.textContent = "Removed from your favorites.";
                } else {
                    const saved = await request(
                        button.dataset.api + "/add",
                        "POST",
                        {
                            propertyId,
                            category: "INTERESTED"
                        }
                    );

                    favorites.set(propertyId, saved.favoriteId);
                    message.textContent = "Added to your favorites.";
                }
            } catch (error) {
                message.textContent = error.message;

                // Refresh when another tab may have changed the record.
                if (error.status === 404 || error.status === 409) {
                    try {
                        await loadFavorites();
                    } catch {
                        message.textContent +=
                            " Reload the page to refresh your favorites.";
                    }
                }
            } finally {
                refreshButton(button);
            }
        });
    });

    async function initialize() {
        try {
            await loadFavorites();
            buttons.forEach(refreshButton);
        } catch (error) {
            buttons.forEach(button => {
                button.disabled = true;
                button.textContent = "Favorites unavailable";
                messageFor(button).textContent =
                    error.message + " Reload the page to try again.";
            });
        }
    }

    initialize();
})();