/*
 * Copyright (c) 2024, 2026, Diego Schivo. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Diego Schivo designates
 * this particular file as subject to the "Classpath" exception as
 * provided by Diego Schivo in the LICENSE file that accompanied this
 * code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Diego Schivo, diego.schivo@janilla.com or visit
 * www.janilla.com if you need additional information or have any questions.
 */
import WebComponent from "./web-component.js";
import tests from "/tests.js";

export default class TestBench extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["test-bench"];
    }

    static get observedAttributes() {
        return ["data-values"];
    }

    connectedCallback() {
        // console.log("TestBench.connectedCallback");
        super.connectedCallback();
        this.customState.tests = Object.entries(tests).map((x, i) => ({
            value: i,
            text: x[0]
        }));
        this.addEventListener("change", this.handleChange);
        this.addEventListener("submit", this.handleSubmit);
    }

    disconnectedCallback() {
        // console.log("TestBench.disconnectedCallback");
        super.disconnectedCallback();
        this.removeEventListener("change", this.handleChange);
        this.removeEventListener("submit", this.handleSubmit);
    }

    handleChange = event => {
        // console.log("TestBench.handleChange", event);
        if (!event.target.matches(":not([name])"))
            return;
        this.querySelectorAll('[name="test"]').forEach(x => x.checked = event.target.checked);
    }

    handleLoad = event => {
        // console.log("TestBench.handleLoad", event);
        const k = this.keys.shift();
        const s = this.customState.tests[k];
        tests[s.text](event.target.contentDocument).then(async () => {
            await new Promise(x => setTimeout(x, 200));
            s.class = "succeeded";
        }).catch(async error => {
            await new Promise(x => setTimeout(x, 200));
            s.class = "failed";
            s.title = error;
        }).finally(async () => {
            await fetch("/test/stop", {
                method: "POST",
                credentials: "include"
            });
            this.interpolateTestFrame = null;
            this.requestDisplay();
            if (!this.keys.length)
                this.querySelectorAll("input, button").forEach(x => x.disabled = false);
        });
    }

    handleSubmit = event => {
        // console.log("TestBench.handleSubmit", event);
        event.preventDefault();
        this.keys = new FormData(event.target).getAll("test");
        this.querySelectorAll("input, button").forEach(x => x.disabled = true);
        this.customState.tests.forEach(x => x.class = null);
        this.requestDisplay();
    }

    async updateDisplay() {
        // console.log("TestBench.updateDisplay");
        this.querySelector("iframe")?.removeEventListener("load", this.handleLoad);
        if (this.keys?.length) {
            await fetch("/test/start", {
                method: "POST",
                credentials: "include"
            });
            localStorage.removeItem("jwtToken");
            this.customState.tests[this.keys[0]].class = "ongoing";
        }
        this.appendChild(this.interpolateDom({
            $template: "",
            testItems: this.customState.tests.map(x => ({
                $template: "test-item",
                ...x
            }))
        }));
        this.querySelector(".test-runner").innerHTML = this.keys?.length ? '<iframe src="/"></iframe>' : "";
        this.querySelector("iframe")?.addEventListener("load", this.handleLoad);
    }
}

export const matchNode = (xpath, context, not) => {
    const q = resolve => {
        const n = context.ownerDocument.evaluate(xpath, context, null, XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue;
        // console.log("matchNode", xpath);
        if (not ? !n : n) {
            // console.log("matchNode", xpath, n);
            resolve(n);
        }
        return n;
    };
    let o, t;
    const r = resolve => {
        return element => {
            if (o) {
                clearTimeout(t);
                o.disconnect();
                o = null;
            }
            setTimeout(() => resolve(element), 50);
        };
    };
    return new Promise((resolve, reject) => {
        const n = q(r(resolve));
        if (not ? n : !n) {
            o = new MutationObserver(() => {
                // console.log("mutation");
                q(r(resolve));
            });
            o.observe(context, { childList: true, subtree: true });
            t = setTimeout(() => {
                if (o) {
                    o.disconnect();
                    o = null;
                }
                reject(new Error(`Timeout (xpath=${xpath})`));
            }, 500);
        }
    });
};
