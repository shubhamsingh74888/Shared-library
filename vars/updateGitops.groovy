def call(Map config) {
    String registry    = config.registry
    String project     = config.project
    String gitOpsRepo  = config.gitOpsRepo
    Integer buildNum   = config.buildNumber

    stage('GitOps — update image tags') {
        withCredentials([string(credentialsId: 'github-token', variable: 'GIT_TOKEN')]) {
            sh """
                rm -rf gitops-workspace
                git clone https://${GIT_TOKEN}@github.com/${gitOpsRepo}.git gitops-workspace
                cd gitops-workspace

                # update frontend image tag
                sed -i 's|image: ${registry}/${project}-frontend:.*|image: ${registry}/${project}-frontend:${buildNum}|g' \
                  kubernetes/frontend-deployment.yml

                # update backend image tag
                sed -i 's|image: ${registry}/${project}-backend:.*|image: ${registry}/${project}-backend:${buildNum}|g' \
                  kubernetes/backend-deployment.yml

                git config user.email "jenkins-ci@portfolio.internal"
                git config user.name  "Jenkins CI"

                git add kubernetes/
                git diff --cached --quiet && echo "No changes to commit" && exit 0

                git commit -m "ci: update image tags to build ${buildNum} [skip ci]"
                git push origin main

                echo "✅ GitOps repo updated — ArgoCD will sync shortly"
            """
        }
    }
}
