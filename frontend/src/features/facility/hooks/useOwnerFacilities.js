import { useEffect, useState } from 'react'
import { getMyFacilities } from '../services/facilityService.js'
import { getFacilityCourts } from '../services/courtService.js'

export default function useOwnerFacilities() {
  const [data, setData] = useState({ facilities: [], courts: [], loading: true, error: '', courtsError: '' })

  useEffect(() => {
    let active = true
    async function load() {
      try {
        const facilities = await getMyFacilities()
        if (!active) return
        setData({ facilities, courts: [], loading: true, error: '', courtsError: '' })
        const results = await Promise.allSettled(facilities.map(async (facility) => {
          const courts = await getFacilityCourts(facility.facilityID)
          return courts.map((court) => ({ ...court, facilityName: facility.name }))
        }))
        if (!active) return
        const failed = results.find((result) => result.status === 'rejected')
        setData({
          facilities,
          courts: results.flatMap((result) => result.status === 'fulfilled' ? result.value : []),
          loading: false,
          error: '',
          courtsError: failed ? 'Disa fusha nuk u ngarkuan.' : '',
        })
      } catch (error) {
        if (active) setData({ facilities: [], courts: [], loading: false, error: error.message, courtsError: '' })
      }
    }
    load()
    return () => { active = false }
  }, [])

  return data
}
