import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router'
import {
  getPendingReports,
  getPendingReviews,
  moderateReview,
  resolveReviewReport,
} from '../services/reviewService.js'
import './AdminReviewsPage.css'

export default function AdminReviewsPage() {
  const [reviews, setReviews] = useState([])
  const [reports, setReports] = useState([])
  const [loading, setLoading] = useState(true)
  const [savingID, setSavingID] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  const loadPending = useCallback(async () => {
    const [pendingReviews, pendingReports] = await Promise.all([
      getPendingReviews(),
      getPendingReports(),
    ])
    setReviews(pendingReviews)
    setReports(pendingReports)
  }, [])

  useEffect(() => {
    let active = true
    loadPending()
      .catch((requestError) => { if (active) setError(requestError.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [loadPending])

  const moderate = async (reviewID, approved) => {
    setSavingID(`review-${reviewID}`)
    setError('')
    setNotice('')
    try {
      await moderateReview(reviewID, approved)
      setNotice(approved ? `Vlerësimi #${reviewID} u miratua.` : `Vlerësimi #${reviewID} u refuzua.`)
      await loadPending()
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSavingID('')
    }
  }

  const resolve = async (reportID, removeReview) => {
    setSavingID(`report-${reportID}`)
    setError('')
    setNotice('')
    try {
      await resolveReviewReport(reportID, removeReview)
      setNotice(`Raportimi #${reportID} u zgjidh.`)
      await loadPending()
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSavingID('')
    }
  }

  return (
    <div className="home">
      <main className="admin-reviews-page">
        <Link to="/admin/dashboard">Kthehu te dashboard-i</Link>
        <h1>Menaxhimi i vlerësimeve</h1>
        <p className="admin-reviews-intro">Shqyrto vlerësimet dhe raportimet që janë në pritje.</p>
        {error && <p className="admin-reviews-error" role="alert">{error}</p>}
        {notice && <p className="admin-reviews-notice" role="status">{notice}</p>}
        {loading && <p>Duke ngarkuar listat…</p>}

        {!loading && (
          <>
            <section className="admin-review-queue">
              <h2>Vlerësimet në pritje</h2>
              {reviews.length === 0 && <p>Nuk ka vlerësime në pritje.</p>}
              {reviews.map((review) => (
                <article className="admin-review-item" key={review.reviewID}>
                  <div className="admin-review-item-heading">
                    <strong>Vlerësimi #{review.reviewID}</strong>
                    <span>Objekti #{review.facilityID} · Rezervimi #{review.bookingID}</span>
                  </div>
                  <p className="admin-review-stars" aria-label={`Nota ${review.rating} nga 5`}>
                    {'★'.repeat(review.rating)}{'☆'.repeat(5 - review.rating)}
                  </p>
                  <p>{review.comment || 'Pa koment.'}</p>
                  <time dateTime={review.createdAt}>{new Date(review.createdAt).toLocaleString('sq-AL')}</time>
                  <div className="admin-review-actions">
                    <button className="button" type="button" onClick={() => moderate(review.reviewID, true)}
                      disabled={savingID === `review-${review.reviewID}`}>
                      Aprovo
                    </button>
                    <button className="button button-secondary" type="button" onClick={() => moderate(review.reviewID, false)}
                      disabled={savingID === `review-${review.reviewID}`}>
                      Refuzo
                    </button>
                  </div>
                </article>
              ))}
            </section>

            <section className="admin-review-queue">
              <h2>Raportimet në pritje</h2>
              {reports.length === 0 && <p>Nuk ka raportime në pritje.</p>}
              {reports.map((report) => (
                <article className="admin-review-item" key={report.reportID}>
                  <div className="admin-review-item-heading">
                    <strong>Raportimi #{report.reportID}</strong>
                    <span>Vlerësimi #{report.reviewID} · Përdoruesi #{report.userID}</span>
                  </div>
                  <p><strong>{report.reason}</strong></p>
                  {report.details && <p>{report.details}</p>}
                  <time dateTime={report.createdAt}>{new Date(report.createdAt).toLocaleString('sq-AL')}</time>
                  <div className="admin-review-actions">
                    <button className="button" type="button" onClick={() => resolve(report.reportID, true)}
                      disabled={savingID === `report-${report.reportID}`}>
                      Zgjidhe dhe hiqe vlerësimin
                    </button>
                    <button className="button button-secondary" type="button" onClick={() => resolve(report.reportID, false)}
                      disabled={savingID === `report-${report.reportID}`}>
                      Zgjidhe pa e hequr
                    </button>
                  </div>
                </article>
              ))}
            </section>
          </>
        )}
      </main>
    </div>
  )
}
