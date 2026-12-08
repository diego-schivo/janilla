# Janilla Ecommerce Template

A rewrite of [Payload Ecommerce Template](https://github.com/payloadcms/payload/tree/main/templates/ecommerce).

[Live Demo](https://ecommercetemplate.janilla.com/) · [Report Bug](https://github.com/diego-schivo/janilla/issues) · [Request Feature](https://github.com/diego-schivo/janilla/issues)

---

## Features

- Original app's functionality
- Admin panel

## Getting Started

Follow these steps to run the project locally on your machine.

### Prerequisites

- Java (v25 or higher)
- Maven

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/diego-schivo/janilla.git
   cd janilla
   ```

2. **Run the app**
   ```bash
   mvn install -pl examples/ecommerce-template/fullstack -am
   mvn exec:exec -pl examples/ecommerce-template/fullstack
   ```

Open <http://localhost:8080> in your browser to see the app.

Open <http://localhost:8080/admin>, then enter credentials demo-author@janilla.com/password to manage your data.

## License

Distributed under the MIT License. See `LICENSE` for more information.
