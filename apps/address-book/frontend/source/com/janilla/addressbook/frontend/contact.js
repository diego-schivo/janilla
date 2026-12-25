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

export default class ContactPage extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["contact"];
    }

    static get observedAttributes() {
        return ["data-time", "slot"];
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
        if (!this.slot)
            return;

        let hs = history.state;
        {
            const c = hs.contact;
            this.appendChild(this.interpolateDom({
                $template: "",
                ...c,
                name: c ? {
                    $template: c.full ? "name" : "no-name",
                    ...c
                } : null,
                twitter: c?.twitter ? {
                    $template: "twitter",
                    ...c
                } : null,
                notes: c?.notes ? {
                    $template: "notes",
                    ...c
                } : null,
                time: new Date().getTime()
            }));
        }

        const sl = this.shadowClosest("sidebar-layout");
        const ae = this.shadowClosest("app-element");
        if (sl.customState.id != hs.contact?.id) {
            const j = await (await fetch(`${ae.customEnv.apiUrl}/contacts/${sl.customState.id}`)).json();
            history.replaceState(hs = {
                ...history.state,
                contact: j
            }, "");
            ae.navigateTo();
        }
    }

    handleSubmit = async event => {
        event.preventDefault();
        event.stopPropagation();

        const ae = this.shadowClosest("app-element");
        const hs = history.state;
        if (event.target.method == "post") {
            if (confirm("Please confirm you want to delete this record.")) {
                const r = await fetch(`${ae.customEnv.apiUrl}/contacts/${hs.contact.id}`, { method: "DELETE" });
                if (r.ok)
                    ae.navigateTo(ae.customEnv.basePath + "/", {
                        ...history.state,
                        contactsDirty: true
                    });
                else {
                    const t = await r.text();
                    alert(t);
                }
            }
        } else
            ae.navigateTo(`${ae.customEnv.basePath}/contacts/${hs.contact.id}/edit`, hs);
    }

    async toggleFavorite() {
        const hs = history.state;
        const c = hs.contact;
        c.favorite = !c.favorite;
        this.requestDisplay(0);

        const ae = this.shadowClosest("app-element");
        const r = await fetch(`${ae.customEnv.apiUrl}/contacts/${c.id}`, {
            method: "PATCH",
            headers: { "content-type": "application/json" },
            body: JSON.stringify({ favorite: c.favorite })
        });

        if (r.ok) {
            const j = await r.json();
            history.replaceState({
                ...history.state,
                contact: j,
                contactsDirty: true
            }, "");
            ae.navigateTo();
        } else {
            const t = await r.text();
            alert(t);

            c.favorite = !c.favorite;
            this.requestDisplay(0);
        }
    }
}
