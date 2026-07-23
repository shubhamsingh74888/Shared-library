def call(Map config) {
    String registry    = config.registry
    String project     = config.project
    String gitOpsRepo  = config.gitOpsRepo
    Integer buildNum   = config.buildNumber

    stage('GitOps — update image tags') {
        withCredentials([string(credentialsId: 'github-token', variable: 'GIT_TOKEN')]) {
            sh """
                # clean any previous clone
                rm -rf gitops-workspace

                git clone https://${GIT_TOKEN}@github.com/${gitOpsRepo}.git gitops-workspace
                cd gitops-workspace

                # update frontend image tag
                sed -i 's|image: ${registry}/${project}-frontend:.*|image: ${registry}/${project}-frontend:${buildNum}|g' \
                  k8s/frontend/deployment.yaml

                # update backend image tag
                sed -i 's|image: ${registry}/${project}-backend:.*|image: ${registry}/${project}-backend:${buildNum}|g' \
                  k8s/backend/deployment.yaml

                # update worker image tag (same backend image)
                sed -i 's|image: ${registry}/${project}-backend:.*|image: ${registry}/${project}-backend:${buildNum}|g' \
                  k8s/worker/deployment.yaml

                git config user.email "jenkins-ci@ai-incubator.internal"
                git config user.name  "Jenkins CI"

                git add k8s/
                git diff --cached --quiet && echo "No changes to commit" && exit 0

                git commit -m "ci: update image tags to build ${buildNum} [skip ci]"
                git push origin main

                echo "✅ GitOps repo updated — ArgoCD will sync shortly"
            """
        }
    }
}
