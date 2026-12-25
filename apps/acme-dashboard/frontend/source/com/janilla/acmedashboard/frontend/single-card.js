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

const icons = ({
    paidAmount: "banknotes",
    pendingAmount: "clock",
    invoiceCount: "inbox",
    customerCount: "user-group"
});

const titles = ({
    paidAmount: "Collected",
    pendingAmount: "Pending",
    invoiceCount: "Total Invoices",
    customerCount: "Total Customers"
});

export default class SingleCard extends WebComponent {

    static get moduleUrl() {
        return import.meta.url;
    }

    static get templateNames() {
        return ["single-card"];
    }

    static get observedAttributes() {
        return ["data-name", "data-time"];
    }

    async updateDisplay() {
        const hs = history.state;
        this.appendChild(this.interpolateDom({
            $template: "",
            icon: icons[this.dataset.name],
            title: titles[this.dataset.name],
            type: ["paidAmount", "pendingAmount"].includes(this.dataset.name) ? "amount" : null,
            value: hs.cards?.[this.dataset.name]
        }));
    }
}
