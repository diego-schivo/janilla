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

export default class AddressBook extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["address-book"];
    }

    static get observedAttributes() {
        return ["data-time"];
    }

    constructor() {
        super();
        this.attachShadow({ mode: "open" });
    }

    async updateDisplay() {
        const ae = this.shadowClosest("app-element");
        const s = this.customState;
        {
            const p = ae.currentPath;
            if (p == "/about")
                s.view = "about";
            else if (p == "/" || p.startsWith("/contacts/"))
                s.view = "sidebar";
            else
                s.view = undefined;
        }

        const hs = history.state;
        const ss = ae.serverState;
        const o = {
            $template: "",
            about: {
                $template: "about",
                slot: s.view == "about" ? "content" : null,
                time: new Date().getTime()
            },
            loading: {
                $template: "loading",
                slot: null
            },
            sidebar: {
                $template: "sidebar",
                slot: s.view == "sidebar"
                    ? (hs.contacts || ss.contacts ? "content" : "new-content")
                    : null,
                time: new Date().getTime()
            }
        };

        if (!Object.values(o).some(x => typeof x == "object" && x.slot == "content"))
            o.loading.slot = "content";

        const f = this.interpolateDom(o);
        this.shadowRoot.append(...f.querySelectorAll("slot"));
        this.appendChild(f);
    }
}
