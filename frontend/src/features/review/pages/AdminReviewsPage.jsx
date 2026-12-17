import { useState } from 'react'
import HomeHeader from '../../facility/components/HomeHeader.jsx'
import { moderateReview, resolveReviewReport } from '../services/reviewService.js'
import './AdminReviewsPage.css'

export default function AdminReviewsPage() {
  const [reviewID, setReviewID] = useState('')
  const [approved, setApproved] = useState('true')
  const [reportID, setReportID] = useState('')
  const [removeReview, setRemoveReview] = useState('false')
  const [savingReview, setSavingReview] = useState(false)
  const [savingReport, setSavingReport] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  const submitModeration = async (event) => {
    event.preventDefault()
    setError('')
    setNotice('')
    setSavingReview(true)

    try {
      await moderateReview(Number(reviewID), approved === 'true')
      setNotice(`Vlerësimi #${reviewID} u ${approved === 'true' ? 'miratua' : 'refuzua'}.`)
      setReviewID('')
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSavingReview(false)
    }
  }

  const submitResolution = async (event) => {
    event.preventDefault()
    setError('')
    setNotice('')
    setSavingReport(true)

    try {
      await resolveReviewReport(Number(reportID), removeReview === 'true')
      setNotice(`Raportimi #${reportID} u zgjidh.`)
      setReportID('')
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSavingReport(false)
    }
  }

  return (
    <div className="home">
      <HomeHeader />
      <main className="admin-reviews-page">
        <h1>Menaxhimi i vlerësimeve</h1>
        <p className="admin-reviews-intro">
          Përdor ID-në e vlerësimit ose raportimit për të kryer veprimin përkatës.
        </p>
        <p className="admin-reviews-limitation" role="note">
          Lista automatike e vlerësimeve dhe raportimeve në pritje nuk është e disponueshme nga backend-i.
          ID-të duhet të merren nga burimi administrativ ekzistues.
        </p>

        {error && <p className="admin-reviews-error" role="alert">Veprimi dështoi: {error}</p>}
        {notice && <p className="admin-reviews-notice" role="status">{notice}</p>}

        <section className="admin-review-action">
          <h2>Moderimi i vlerësimit</h2>
          <form className="admin-review-form" onSubmit={submitModeration}>
            <label htmlFor="moderation-review-id">ID e vlerësimit</label>
            <input
              id="moderation-review-id"
              type="number"
              min="1"
              step="1"
              value={reviewID}
              onChange={(event) => setReviewID(event.target.value)}
              required
            />
            <label htmlFor="moderation-decision">Vendimi</label>
            <select id="moderation-decision" value={approved} onChange={(event) => setApproved(event.target.value)}>
              <option value="true">Aprovo</option>
              <option value="false">Refuzo / hiq</option>
            </select>
            <button className="button" type="submit" disabled={savingReview}>
              {savingReview ? 'Duke ruajtur…' : 'Ruaj vendimin'}
            </button>
          </form>
        </section>

        <section className="admin-review-action">
          <h2>Zgjidhja e raportimit</h2>
          <form className="admin-review-form" onSubmit={submitResolution}>
            <label htmlFor="resolution-report-id">ID e raportimit</label>
            <input
              id="resolution-report-id"
              type="number"
              min="1"
              step="1"
              value={reportID}
              onChange={(event) => setReportID(event.target.value)}
              required
            />
            <label htmlFor="resolution-decision">Veprimi ndaj vlerësimit</label>
            <select
              id="resolution-decision"
              value={removeReview}
              onChange={(event) => setRemoveReview(event.target.value)}
            >
              <option value="false">Zgjidhe raportimin pa hequr vlerësimin</option>
              <option value="true">Zgjidhe raportimin dhe hiqe vlerësimin</option>
            </select>
            <button className="button" type="submit" disabled={savingReport}>
              {savingReport ? 'Duke zgjidhur…' : 'Zgjidhe raportimin'}
            </button>
          </form>
        </section>
      </main>
    </div>
  )
}
