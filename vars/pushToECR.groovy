def call(Map config) {
    String registry  = config.registry
    String project   = config.project
    String region    = config.region
    Integer buildNum = config.buildNumber

    stage('Push — ECR') {
        withCredentials([
            [
                $class:            'AmazonWebServicesCredentialsBinding',
                credentialsId:     'aws-credentials',
                accessKeyVariable: 'AWS_ACCESS_KEY_ID',
                secretKeyVariable: 'AWS_SECRET_ACCESS_KEY'
            ]
        ]) {
            sh """
                aws ecr get-login-password \
                  --region ${region} \
                | docker login \
                  --username AWS \
                  --password-stdin ${registry}

                docker push ${registry}/${project}-frontend:${buildNum}
                docker push ${registry}/${project}-frontend:latest

                docker push ${registry}/${project}-backend:${buildNum}
                docker push ${registry}/${project}-backend:latest
            """
        }
    }
}
