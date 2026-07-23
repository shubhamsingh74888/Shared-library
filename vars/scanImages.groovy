def call(Map config) {
    String registry  = config.registry
    String project   = config.project
    Integer buildNum = config.buildNumber

    stage('Scan — frontend') {
        sh """
            trivy image \
              --exit-code 1 \
              --severity HIGH,CRITICAL \
              --format template \
              --template '@/usr/local/share/trivy/templates/html.tpl' \
              --output trivy-frontend-${buildNum}.html \
              ${registry}/${project}-frontend:${buildNum} || true

            trivy image \
              --exit-code 1 \
              --severity HIGH,CRITICAL \
              --ignore-unfixed \
              ${registry}/${project}-frontend:${buildNum}
        """
        archiveArtifacts artifacts: "trivy-frontend-${buildNum}.html", allowEmptyArchive: true
    }

    stage('Scan — backend') {
        sh """
            trivy image \
              --exit-code 1 \
              --severity HIGH,CRITICAL \
              --format template \
              --template '@/usr/local/share/trivy/templates/html.tpl' \
              --output trivy-backend-${buildNum}.html \
              ${registry}/${project}-backend:${buildNum} || true

            trivy image \
              --exit-code 1 \
              --severity HIGH,CRITICAL \
              --ignore-unfixed \
              ${registry}/${project}-backend:${buildNum}
        """
        archiveArtifacts artifacts: "trivy-backend-${buildNum}.html", allowEmptyArchive: true
    }
}
