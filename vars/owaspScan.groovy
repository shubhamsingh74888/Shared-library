def call(Map config) {
    String project = config.project

    stage('OWASP Dependency Check') {
        dir('frontend') {
            sh """
                dependency-check.sh \
                  --project "${project}-frontend" \
                  --scan . \
                  --format HTML \
                  --out owasp-report-frontend \
                  --failOnCVSS 7 || true
            """
        }
        dir('backend') {
            sh """
                dependency-check.sh \
                  --project "${project}-backend" \
                  --scan . \
                  --format HTML \
                  --out owasp-report-backend \
                  --failOnCVSS 7 || true
            """
        }
        archiveArtifacts artifacts: 'owasp-report-frontend/**, owasp-report-backend/**', allowEmptyArchive: true
    }
}
