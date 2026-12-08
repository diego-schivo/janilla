/*
 * MIT License
 *
 * Copyright (c) 2024 Vercel, Inc.
 * Copyright (c) 2024-2026 Diego Schivo
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
import WebComponent from "base/web-component";

export default class LoginPage extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["login-page"];
    }

    static get observedAttributes() {
        return [];
    }

    connectedCallback() {
        super.connectedCallback();
        this.addEventListener("submit", this.handleSubmit);
    }

    disconnectedCallback() {
        this.removeEventListener("submit", this.handleSubmit);
        super.disconnectedCallback();
    }

    handleSubmit = async event => {
        event.preventDefault();

        const b = event.submitter;
        if (b.getAttribute("aria-disabled") === "true")
            return;

        b.setAttribute("aria-disabled", "true");
        try {
            const ae = this.shadowClosest("app-element");
            const d = new FormData(event.target);
            const j = await (await fetch(`${ae.customEnv.apiUrl}/users/login`, {
                method: "POST",
                credentials: "include",
                headers: { "content-type": "application/json" },
                body: JSON.stringify(Object.fromEntries(d))
            })).json();
            const u = typeof j === "object" && j.$type === "User" ? j : null;
            this.querySelector(".error").innerHTML = !u ? "Invalid credentials." : "";
            if (u)
                ae.navigateTo(`${ae.customEnv.basePath}/dashboard`);
        } finally {
            b.setAttribute("aria-disabled", "false");
        }
    }
}
