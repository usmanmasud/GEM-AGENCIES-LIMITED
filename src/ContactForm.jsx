import { contact, services } from './content.js'

// No server needed: the form opens the visitor's email app with the
// message already written.
export default function ContactForm() {
  function handleSubmit(event) {
    event.preventDefault()
    const data = Object.fromEntries(new FormData(event.currentTarget))
    const body = `Hello GEM Agencies,\n\nMy name is ${data.name}. I am interested in: ${data.service}.\n\n${data.message}`

    const subject = encodeURIComponent(`Enquiry: ${data.service}`)
    window.location.href = `mailto:${contact.email}?subject=${subject}&body=${encodeURIComponent(body)}`
  }

  return (
    <form onSubmit={handleSubmit}>
      <label>
        Your name
        <input name="name" autoComplete="name" required />
      </label>
      <label>
        Service
        <select name="service">
          {services.map((s) => (
            <option key={s.id}>{s.name}</option>
          ))}
        </select>
      </label>
      <label>
        What do you need help with?
        <textarea name="message" rows="4" required />
      </label>
      <button className="button" type="submit">
        Send by email
      </button>
    </form>
  )
}
