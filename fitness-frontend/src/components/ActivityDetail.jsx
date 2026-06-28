import React, { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { getActivityDetail } from '../services/api'
import { Box, Card, CardContent, Divider, Typography } from '@mui/material'

const ActivityDetail = () => {
  const { id } = useParams()
  const [activity, setActivity] = useState(null)

  // Function to fetch activity detail
  const fetchActivityDetail = async () => {
    try {
      const response = await getActivityDetail(id)
      setActivity(response.data)
    } catch (error) {
      console.error(error)
    }
  }

  // Fetch on component mount + poll every 5 seconds
  useEffect(() => {
    fetchActivityDetail() // initial fetch

    const interval = setInterval(() => {
      fetchActivityDetail()
    }, 5000) // every 5 seconds

    return () => clearInterval(interval) // cleanup
  }, [id])

  if (!activity) {
    return <Typography>Loading...</Typography>
  }

  // Only show recommendation card if there is real data
  const hasRecommendations =
    (activity?.recommendation && activity.recommendation.trim() !== '') ||
    (activity?.improvements?.length > 0) ||
    (activity?.suggestions?.length > 0) ||
    (activity?.safety?.length > 0)

  return (
    <Box sx={{ maxWidth: 800, mx: 'auto', p: 2 }}>
      {/* Activity Details */}
      <Card sx={{ mb: 2 }}>
        <CardContent>
          <Typography variant="h5" gutterBottom>
            Activity Details
          </Typography>
          <Typography>Type: {activity.type}</Typography>
          <Typography>Duration: {activity.duration} minutes</Typography>
          <Typography>Calories Burned: {activity.caloriesBurned}</Typography>
          <Typography>
            Date: {new Date(activity.createdAt).toLocaleString()}
          </Typography>
        </CardContent>
      </Card>

      {/* AI Recommendation Card */}
      {hasRecommendations && (
        <Card>
          <CardContent>
            <Typography variant="h5" gutterBottom>
              AI Recommendation
            </Typography>

            {/* Analysis */}
            {activity?.recommendation && activity.recommendation.trim() !== '' && (
              <>
                <Typography variant="h6">Analysis</Typography>
                <Typography paragraph>{activity.recommendation}</Typography>
              </>
            )}

            {/* Improvements */}
            {activity?.improvements?.length > 0 && (
              <>
                <Divider sx={{ my: 2 }} />
                <Typography variant="h6">Improvements</Typography>
                {activity.improvements.map((improvement, index) => (
                  <Typography key={index} paragraph>
                    • {improvement}
                  </Typography>
                ))}
              </>
            )}

            {/* Suggestions */}
            {activity?.suggestions?.length > 0 && (
              <>
                <Divider sx={{ my: 2 }} />
                <Typography variant="h6">Suggestions</Typography>
                {activity.suggestions.map((suggestion, index) => (
                  <Typography key={index} paragraph>
                    • {suggestion}
                  </Typography>
                ))}
              </>
            )}

            {/* Safety Guidelines */}
            {activity?.safety?.length > 0 && (
              <>
                <Divider sx={{ my: 2 }} />
                <Typography variant="h6">Safety Guidelines</Typography>
                {activity.safety.map((item, index) => (
                  <Typography key={index} paragraph>
                    • {item}
                  </Typography>
                ))}
              </>
            )}
          </CardContent>
        </Card>
      )}
    </Box>
  )
}

export default ActivityDetail