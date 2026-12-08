[![Maven Central Version](https://img.shields.io/maven-central/v/com.janilla/janilla)](https://central.sonatype.com/artifact/com.janilla/janilla)
[![Java CI with Maven](https://github.com/diego-schivo/janilla/actions/workflows/maven.yml/badge.svg)](https://github.com/diego-schivo/janilla/actions/workflows/maven.yml)

# Janilla

Zero-dependency headless CMS inspired by [Payload](https://payloadcms.com/), built for Plain Java and Vanilla JS rich-content apps.

[Official Website](https://janilla.com/) · [Report Bug](https://github.com/diego-schivo/janilla/issues) · [Request Feature](https://github.com/diego-schivo/janilla/discussions)

---

## Features

- Completely free and open-source
- Versions and drafts
- Block-based layout builder
- Customizable Vanilla JS admin

## Tech Stack

- **Frontend:** Plain Java, Vanilla JS, HTML, CSS
- **Backend:** Plain Java
- **Database:** Plain Java rewrite of SQLite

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

2. **Install modules**
   ```bash
   mvn install
   ```

3. **Create a new app**
   ```bash
   mvn exec:exec -pl tools/create-example
   ```

4. **Run the app**
   ```bash
   mvn install -pl examples/foo-bar/fullstack -am
   mvn exec:exec -pl examples/foo-bar/fullstack
   ```

Open <http://localhost:8080> in your browser to see the app.

## Contributing

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

Distributed under the GNU General Public License v2.0 only with the Classpath 2.0 linking exception. See `LICENSE` and `ADDITIONAL_LICENSE_INFO` for more information.
