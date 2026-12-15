export default function RoutePlaceholder({ title, role }) {
  return (
    <main className="route-placeholder">
      <h1>{title}</h1>
      <p>Kjo faqe do të lidhet me modulin përkatës.</p>
      {role && <p>Qasje për rolin: {role}</p>}
    </main>
  )
}
