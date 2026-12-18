import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import HomeHeader from '../../facility/components/HomeHeader.jsx'
import { getMyFacilities } from '../../facility/services/facilityService.js'
import { getFacilityCourts } from '../../facility/services/courtService.js'
import PriceRuleForm from '../components/PriceRuleForm.jsx'
import {
  activatePriceRule,
  createPriceRule,
  deactivatePriceRule,
  getPriceRules,
  updatePriceRule,
} from '../services/priceRuleService.js'
import '../../facility/pages/HomePage.css'
import '../../facility/pages/PartnerPage.css'
import './PriceRulesPage.css'

const dayLabels = {
  MONDAY: 'E hënë',
  TUESDAY: 'E martë',
  WEDNESDAY: 'E mërkurë',
  THURSDAY: 'E enjte',
  FRIDAY: 'E premte',
  SATURDAY: 'E shtunë',
  SUNDAY: 'E diel',
}

function formatTime(value) {
  return value?.slice(0, 5) ?? '—'
}

export default function PriceRulesPage() {
  const [courts, setCourts] = useState(null)
  const [courtID, setCourtID] = useState('')
  const [rules, setRules] = useState([])
  const [editingRule, setEditingRule] = useState(null)
  const [showForm, setShowForm] = useState(false)
  const [loadingCourts, setLoadingCourts] = useState(true)
  const [loadingRules, setLoadingRules] = useState(false)
  const [saving, setSaving] = useState(false)
  const [pendingRuleID, setPendingRuleID] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  useEffect(() => {
    let active = true
    getMyFacilities()
      .then((facilities) => Promise.all(facilities.map(async (facility) => {
        const facilityCourts = await getFacilityCourts(facility.facilityID)
        return facilityCourts.map((court) => ({ ...court, facilityName: facility.name }))
      })))
      .then((courtLists) => {
        if (!active) return
        const ownedCourts = courtLists.flat()
        setCourts(ownedCourts)
        if (ownedCourts.length > 0) setCourtID(String(ownedCourts[0].courtID))
      })
      .catch((requestError) => {
        if (active) setError(requestError.message || 'Fushat e tua nuk u ngarkuan.')
      })
      .finally(() => {
        if (active) setLoadingCourts(false)
      })

    return () => { active = false }
  }, [])

  useEffect(() => {
    let active = true
    if (!courtID) {
      setRules([])
      return () => { active = false }
    }

    setLoadingRules(true)
    setError('')
    getPriceRules(courtID)
      .then((result) => {
        if (active) setRules(Array.isArray(result) ? result : [])
      })
      .catch((requestError) => {
        if (active) setError(requestError.message || 'Rregullat e çmimeve nuk u ngarkuan.')
      })
      .finally(() => {
        if (active) setLoadingRules(false)
      })

    return () => { active = false }
  }, [courtID])

  async function saveRule(ruleData) {
    setError('')
    setNotice('')
    setSaving(true)
    try {
      if (editingRule) {
        const updated = await updatePriceRule(editingRule.pRuleID, ruleData)
        setRules((current) => current.map((rule) => rule.pRuleID === updated.pRuleID ? updated : rule))
        setNotice('Rregulli i çmimit u ndryshua.')
      } else {
        const created = await createPriceRule(ruleData)
        setRules((current) => [...current, created].sort((a, b) => a.pricePerHour - b.pricePerHour))
        setNotice('Rregulli i çmimit u krijua.')
      }
      setEditingRule(null)
      setShowForm(false)
    } catch (requestError) {
      setError(requestError.message || 'Rregulli nuk u ruajt.')
    } finally {
      setSaving(false)
    }
  }

  async function toggleRule(rule) {
    setError('')
    setNotice('')
    setPendingRuleID(rule.pRuleID)
    try {
      const updated = rule.active
        ? await deactivatePriceRule(rule.pRuleID)
        : await activatePriceRule(rule.pRuleID)
      setRules((current) => current.map((item) => item.pRuleID === updated.pRuleID ? updated : item))
      setNotice(updated.active ? 'Rregulli u aktivizua.' : 'Rregulli u çaktivizua.')
    } catch (requestError) {
      setError(requestError.message || 'Statusi i rregullit nuk u ndryshua.')
    } finally {
      setPendingRuleID(null)
    }
  }

  const selectedCourt = courts?.find((court) => String(court.courtID) === courtID)

  return (
    <div className="home">
      <HomeHeader />
      <main className="partner price-rules-page">
        <Link className="back-link" to="/partner/facilities">Kthehu te objektet e mia</Link>
        <h1>Rregullat e çmimeve</h1>
        <p className="partner-text">Krijo dhe menaxho çmimet për fushat e tua.</p>

        {error && <p className="court-empty" role="alert">{error}</p>}
        {notice && <p className="court-empty" role="status">{notice}</p>}
        {loadingCourts && <p className="partner-text">Duke ngarkuar fushat…</p>}
        {!loadingCourts && courts?.length === 0 && (
          <p className="court-empty">Nuk ke ende fusha për të cilat mund të krijosh rregulla çmimesh.</p>
        )}

        {!loadingCourts && courts?.length > 0 && (
          <>
            <label className="price-rule-court-select">
              Zgjidh fushën
              <select value={courtID} onChange={(event) => {
                setCourtID(event.target.value)
                setShowForm(false)
                setEditingRule(null)
                setNotice('')
              }}>
                {courts.map((court) => (
                  <option key={court.courtID} value={court.courtID}>
                    {court.name} — {court.facilityName}
                  </option>
                ))}
              </select>
            </label>

            <div className="price-rules-heading">
              <h2>{selectedCourt?.name ?? 'Rregullat e fushës'}</h2>
              {!showForm && (
                <button className="button" type="button" onClick={() => {
                  setEditingRule(null)
                  setShowForm(true)
                  setError('')
                }}>
                  Shto rregull
                </button>
              )}
            </div>

            {showForm && (
              <section className="price-rule-editor">
                <h3>{editingRule ? 'Ndrysho rregullin' : 'Krijo rregull'}</h3>
                <PriceRuleForm
                  key={editingRule?.pRuleID ?? 'new'}
                  courtID={courtID}
                  rule={editingRule}
                  saving={saving}
                  onSave={saveRule}
                  onCancel={() => { setShowForm(false); setEditingRule(null) }}
                />
              </section>
            )}

            {loadingRules && <p className="partner-text">Duke ngarkuar rregullat…</p>}
            {!loadingRules && rules.length === 0 && !error && (
              <p className="court-empty">Kjo fushë nuk ka ende rregulla çmimesh.</p>
            )}
            {!loadingRules && rules.length > 0 && (
              <div className="price-rules-table-wrap">
                <table className="partner-table price-rules-table">
                  <thead>
                    <tr>
                      <th scope="col">Rregulli</th>
                      <th scope="col">Dita dhe orari</th>
                      <th scope="col">Çmimi/orë</th>
                      <th scope="col">Vlefshmëria</th>
                      <th scope="col">Statusi</th>
                      <th scope="col">Veprimet</th>
                    </tr>
                  </thead>
                  <tbody>
                    {rules.map((rule) => (
                      <tr key={rule.pRuleID}>
                        <th scope="row">{rule.name}</th>
                        <td>{dayLabels[rule.dayOfWeek] ?? rule.dayOfWeek}, {formatTime(rule.startTime)}–{formatTime(rule.endTime)}</td>
                        <td>{Number(rule.pricePerHour).toFixed(2)} {rule.currency}</td>
                        <td>{rule.validFrom} – {rule.validTo}</td>
                        <td><span className={`status ${rule.active ? 'status-approved' : 'status-inactive'}`}>{rule.active ? 'Aktiv' : 'Joaktiv'}</span></td>
                        <td className="price-rule-actions">
                          <button className="button-plain" type="button" onClick={() => {
                            setEditingRule(rule)
                            setShowForm(true)
                            setError('')
                          }}>Ndrysho</button>
                          <button
                            className="button-plain"
                            type="button"
                            disabled={pendingRuleID !== null}
                            onClick={() => toggleRule(rule)}
                          >
                            {pendingRuleID === rule.pRuleID
                              ? 'Duke ndryshuar…'
                              : rule.active ? 'Çaktivizo' : 'Aktivizo'}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </>
        )}
      </main>
      <footer className="home-footer"><p>© 2026 SportBook Kosova</p></footer>
    </div>
  )
}
