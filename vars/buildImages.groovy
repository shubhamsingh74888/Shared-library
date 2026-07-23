def call(Map config) {
    String registry  = config.registry
    String project   = config.project
    Integer buildNum = config.buildNumber

    stage('Build — frontend') {
        dir('frontend') {
            sh """
                docker build \
                  --build-arg BUILD_NUMBER=${buildNum} \
                  -t ${registry}/${project}-frontend:${buildNum} \
                  -t ${registry}/${project}-frontend:latest \
                  .
            """
        }
    }

    stage('Build — backend') {
        dir('backend') {
            sh """
                docker build \
                  --build-arg BUILD_NUMBER=${buildNum} \
                  -t ${registry}/${project}-backend:${buildNum} \
                  -t ${registry}/${project}-backend:latest \
                  .
            """
        }
    }
}
