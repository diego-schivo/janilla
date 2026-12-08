/*
 * MIT License
 *
 * Copyright (c) 2010-2026 Google LLC. https://angular.dev/license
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

export default class Details extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["details"];
    }

    static get observedAttributes() {
        return ["data-id"];
    }

    connectedCallback() {
        super.connectedCallback();
        this.addEventListener("submit", this.handleSubmit);
    }

    disconnectedCallback() {
        this.removeEventListener("submit", this.handleSubmit);
        super.disconnectedCallback();
    }

    async updateDisplay() {
        let hs = history.state;
        const ae = this.shadowClosest("app-element");

        if (!Object.hasOwn(hs, "location"))
            history.replaceState(hs = {
                ...hs,
                location: ae.serverState?.location
            }, "");

        if (this.dataset.id != hs.location?.id) {
            const u = new URL(`${ae.customEnv.apiUrl}/locations/${this.dataset.id}`, location.href);
            const l = await (await fetch(u)).json();
            history.replaceState(hs = {
                ...hs,
                location: l
            }, "");
        }

        this.appendChild(this.interpolateDom({
            $template: "",
            ...hs.location
        }));
    }

    handleSubmit = event => {
        event.preventDefault();

        const d = new FormData(event.target);
        const fn = d.get("firstName");
        const ln = d.get("lastName");
        const e = d.get("email");
        console.log(`Homes application received: firstName: ${fn}, lastName: ${ln}, email: ${e}.`);
    }
}
