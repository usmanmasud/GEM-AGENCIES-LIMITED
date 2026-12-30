import { useState } from 'react'
import ContactForm from './ContactForm.jsx'
import Gem from './Gem.jsx'
import { clients, contact, services } from './content.js'

export default function App() {
  const [active, setActive] = useState(null)

  return (
    <>
      <div className="hero" id="top">
        <header className="wrap nav">
          <a className="brand" href="#top">
            <img src="/favicon.svg" alt="" width="32" height="32" />
            GEM Agencies
          </a>
          <nav aria-label="Main">
            <a href="#services">Services</a>
            <a href="#clients">Who we help</a>
            <a href="#contact">Contact</a>
          </nav>
        </header>

        <section className="wrap hero-body">
          <div>
            <h1>Every side of your business, brilliantly cut.</h1>
            <p className="lead">
              GEM Agencies Limited is a full-service business and creative agency. We help you
              grow, build your brand and get professional support in one place.
            </p>
            <a className="button light" href="#contact">Talk to us</a>
          </div>
          <Gem active={active} />
        </section>

        <ul className="wrap facets">
          {services.map((s) => (
            <li key={s.id}>
              <a
                href={`#${s.id}`}
                onMouseEnter={() => setActive(s.id)}
                onMouseLeave={() => setActive(null)}
                onFocus={() => setActive(s.id)}
                onBlur={() => setActive(null)}
              >
                {s.name}
              </a>
            </li>
          ))}
        </ul>
      </div>

      <main>
        <section className="wrap section" id="services">
          <h2>What we do</h2>
          <div className="services">
            {services.map((s) => (
              <article key={s.id} id={s.id}>
                <h3>{s.name}</h3>
                <p>{s.text}</p>
                <ul>
                  {s.items.map((item) => (
                    <li key={item}>{item}</li>
                  ))}
                </ul>
              </article>
            ))}
          </div>
        </section>

        <section className="tint" id="clients">
          <div className="wrap section">
            <h2>Who we help</h2>
            <dl className="clients">
              {clients.map((c) => (
                <div key={c.name}>
                  <dt>{c.name}</dt>
                  <dd>{c.text}</dd>
                </div>
              ))}
            </dl>
          </div>
        </section>

        <section className="wrap section contact" id="contact">
          <div>
            <h2>Tell us what you are working on</h2>
            <p>Send a short message and we will reply with how we can help.</p>
            <address>
              <a href={`mailto:${contact.email}`}>{contact.email}</a>
            </address>
          </div>
          <ContactForm />
        </section>
      </main>

      <footer>
        <div className="wrap">
          <span>© {new Date().getFullYear()} GEM Agencies Limited</span>
          <a href="/privacy.html">Privacy policy</a>
        </div>
      </footer>
    </>
  )
}
