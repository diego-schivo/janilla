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

export default class SidebarLayout extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["sidebar-layout"];
    }

    static get observedAttributes() {
        return ["data-time", "slot"];
    }

    constructor() {
        super();
        this.attachShadow({ mode: "open" });
    }

    connectedCallback() {
        super.connectedCallback();
        this.shadowRoot.addEventListener("click", this.handleClick);
        this.shadowRoot.addEventListener("input", this.handleInput);
        this.shadowRoot.addEventListener("submit", this.handleSubmit);
    }

    disconnectedCallback() {
        this.shadowRoot.removeEventListener("click", this.handleClick);
        this.shadowRoot.removeEventListener("input", this.handleInput);
        this.shadowRoot.removeEventListener("submit", this.handleSubmit);
        super.disconnectedCallback();
    }

    async updateDisplay() {
        if (!this.slot)
            return;

        let hs = history.state;
        const ae = this.shadowClosest("app-element");
        if (!hs.contacts && ae.serverState.contacts)
            history.replaceState(hs = {
                ...hs,
                contacts: ae.serverState.contacts
            }, "");

        if (!hs.contact && ae.serverState.contact)
            history.replaceState(hs = {
                ...hs,
                contact: ae.serverState.contact
            }, "");

        const s = this.customState;
        {
            const p = ae.currentPath;
            const m = p.match(/\/contacts\/([^/]+)(\/edit)?/);
            s.id = m?.[1];
            s.edit = m?.[2];

            const pp = new URLSearchParams(location.search);
            s.q = pp.get("q");
        }

        const f = this.interpolateDom({
            ...ae.baseInput,
            $template: "",
            search: {
                $template: "search",
                input: {
                    class: s.q != hs.q ? "loading" : null,
                    value: s.q
                },
                spinner: { hidden: s.q == hs.q }
            },
            contacts: {
                $template: hs.contacts?.length ? "contacts" : "no-contacts",
                items: hs.contacts?.map(x => ({
                    $template: "item",
                    ...x,
                    href: `${ae.customEnv.basePath}/contacts/${x.id}`,
                    class: x.id == hs.contact?.id ? "active"
                        : x.id == s.id ? "pending" : null,
                    name: {
                        $template: x.full ? "name" : "no-name",
                        ...x
                    },
                    favorite: x.favorite ? { $template: "favorite" } : null
                }))
            },
            detail: { class: s.id && s.id != hs.contact?.id ? "loading" : null },
            home: {
                $template: "home",
                slot: !hs.contact || !s.id ? "content" : null,
                time: new Date().getTime()
            },
            contact: {
                $template: "contact",
                slot: s.id && !s.edit ? (hs.contact ? "content" : "new-content") : null,
                time: new Date().getTime()
            },
            editContact: {
                $template: "edit-contact",
                slot: s.id && s.edit ? (hs.contact ? "content" : "new-content") : null,
                time: new Date().getTime()
            }
        });
        this.shadowRoot.append(...f.querySelectorAll("link, #sidebar, #detail"));
        this.appendChild(f);

        if (!hs.contacts || hs.contactsDirty || s.q != hs.q) {
            const u = new URL(`${ae.customEnv.apiUrl}/contacts`, location.href);
            if (s.q)
                u.searchParams.append("search", s.q);
            const j = await (await fetch(u)).json();

            history.replaceState(hs = {
                ...history.state,
                contacts: j.elements,
                contactsDirty: undefined,
                q: s.q
            }, "");
            ae.navigateTo();
        }
    }

    handleClick = event => {
        const el = event.target.closest("a");
        if (!el)
            return;

        event.preventDefault();

        const ae = this.shadowClosest("app-element");
		const hs = history.state;
        ae.navigateTo(el.href, {
			contacts: hs.contacts,
			contact: hs.contact
		});
    }

    handleInput = event => {
        const el = event.target.closest("#q");
        if (!el)
            return;

        const s = this.customState;
        if (typeof s.timeout == "number") {
            clearTimeout(s.timeout);
            s.timeout = undefined;
        }

        const q1 = new URLSearchParams(location.search).get("q");
        const q2 = el.value;
        if (q1 == q2)
            return;

        s.timeout = setTimeout(() => {
			const ae = this.shadowClosest("app-element");
            const u = new URL(ae.customEnv.basePath + "/", location.href);
            u.searchParams.set("q", q2);
            history[q1 ? "replaceState" : "pushState"](history.state, "", u.pathname + u.search);

            ae.navigateTo();
        }, 500);
    }

    handleSubmit = async event => {
        const el = event.target.closest("#sidebar");
        if (!el)
            return;

        event.preventDefault();
        event.stopPropagation();

        const ae = this.shadowClosest("app-element");
        const r = await fetch(`${ae.customEnv.apiUrl}/contacts`, {
            method: "POST",
            headers: { "content-type": "application/json" },
            body: JSON.stringify({})
        });

        if (r.ok) {
            const j = await r.json();
            ae.navigateTo(`${ae.customEnv.basePath}/contacts/${j.id}/edit`, {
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
