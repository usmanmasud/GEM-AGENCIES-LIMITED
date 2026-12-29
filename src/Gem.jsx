// The gem's outer facets each belong to one service and light up with it.
const facets = [
  { service: 'marketing', points: '10,130 110,20 130,130', fill: '#a3173f' },
  { service: 'marketing', points: '110,20 200,20 130,130', fill: '#c42850' },
  { service: 'business', points: '200,20 290,20 270,130', fill: '#e2506a' },
  { service: 'business', points: '290,20 390,130 270,130', fill: '#b81f49' },
  { service: 'talent', points: '10,130 130,130 200,350', fill: '#8c1236' },
  { service: 'digital', points: '270,130 390,130 200,350', fill: '#981539' },
  { points: '200,20 270,130 130,130', fill: '#f47c78' },
  { points: '130,130 270,130 200,350', fill: '#d13858' },
]

export default function Gem({ active }) {
  return (
    <svg className="gem" viewBox="0 10 400 350" aria-hidden="true">
      {facets.map((f) => (
        <polygon
          key={f.points}
          points={f.points}
          style={{ fill: active && active === f.service ? '#ffd9c7' : f.fill }}
        />
      ))}
    </svg>
  )
}
