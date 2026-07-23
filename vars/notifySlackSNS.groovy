def call(Map config) {
    String status    = config.status           // 'SUCCESS' | 'FAILURE'
    String project   = config.project
    Integer buildNum = config.buildNumber
    String buildUrl  = config.buildUrl
    String region    = config.region
    String stageName = config.get('stageName', 'unknown')

    // Slack colour and emoji
    String colour  = (status == 'SUCCESS') ? 'good'   : 'danger'
    String emoji   = (status == 'SUCCESS') ? '✅'      : '❌'
    String verb    = (status == 'SUCCESS') ? 'deployed successfully' : "failed at stage: *${stageName}*"

    String slackMsg = "${emoji} *${project}* build *#${buildNum}* ${verb}\n<${buildUrl}|View build logs>"

    // Slack notification
    withCredentials([string(credentialsId: 'slack-webhook', variable: 'SLACK_URL')]) {
        sh """
            curl -s -X POST '${SLACK_URL}' \
              -H 'Content-Type: application/json' \
              -d '{"text": "${slackMsg}", "username": "Jenkins CI", "icon_emoji": ":jenkins:"}'
        """
    }

    // SNS notification
    withCredentials([
        string(credentialsId: 'sns-topic-arn', variable: 'SNS_ARN'),
        [
            $class:            'AmazonWebServicesCredentialsBinding',
            credentialsId:     'aws-credentials',
            accessKeyVariable: 'AWS_ACCESS_KEY_ID',
            secretKeyVariable: 'AWS_SECRET_ACCESS_KEY'
        ]
    ]) {
        String snsMsg = "${project} | Build #${buildNum} | ${status} | ${verb} | ${buildUrl}"
        sh """
            aws sns publish \
              --topic-arn "${SNS_ARN}" \
              --subject "${project} CI — ${status}" \
              --message "${snsMsg}" \
              --region ${region}
        """
    }
}
