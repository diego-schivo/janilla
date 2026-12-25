/*
 * MIT License
 *
 * Copyright (c) React Training LLC 2015-2019
 * Copyright (c) Remix Software Inc. 2020-2021
 * Copyright (c) Shopify Inc. 2022-2023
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

export default class EditContact extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["edit-contact"];
    }

    static get observedAttributes() {
        return ["data-time", "slot"];
    }

    connectedCallback() {
        super.connectedCallback();
        this.addEventListener("click", this.handleClick);
        this.addEventListener("submit", this.handleSubmit);
    }

    disconnectedCallback() {
        this.removeEventListener("click", this.handleClick);
        this.removeEventListener("submit", this.handleSubmit);
        super.disconnectedCallback();
    }

    async updateDisplay() {
        let hs = history.state;
        if (!this.slot) {
            /*
            if (hs.contact)
                history.replaceState(hs = {
                    ...hs,
                    contact: undefined
                }, "");
            */
            return;
        }

        const ae = this.shadowClosest("app-element");
        if (!hs.contact && ae.serverState.contact)
            history.replaceState(hs = {
                ...hs,
                contact: ae.serverState.contact
            }, "");

        this.appendChild(this.interpolateDom({
            $template: "",
            ...hs.contact
        }));

        const sl = this.shadowClosest("sidebar-layout");
        if (sl.customState.id != hs.contact?.id) {
            const j = await (await fetch(`${ae.customEnv.apiUrl}/contacts/${sl.customState.id}`)).json();

            history.replaceState(hs = {
                ...history.state,
                contact: j
            }, "");
            ae.navigateTo();
        }
    }

    handleClick = event => {
        if (!event.target.matches('[type="button"]'))
            return;

        event.stopPropagation();
        history.back();
    }

    handleSubmit = async event => {
        event.preventDefault();
        event.stopPropagation();

        const ae = this.shadowClosest("app-element");
        const hs = history.state;
        const r = await fetch(`${ae.customEnv.apiUrl}/contacts/${hs.contact.id}`, {
            method: "PUT",
            headers: { "content-type": "application/json" },
            body: JSON.stringify(Object.fromEntries(new FormData(event.target)))
        });
        if (r.ok) {
            const u = new URL(`${ae.customEnv.basePath}/contacts/${hs.contact.id}`, location.href);
            const j = await r.json();
            ae.navigateTo(u, {
                ...history.state,
                contact: j,
                contactsDirty: true
            });
        } else {
            const t = await r.text();
            alert(t);
        }
    }
}
