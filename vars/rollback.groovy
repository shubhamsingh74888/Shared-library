def call(Map config) {
    String gitOpsRepo = config.gitOpsRepo
    String project     = config.project

    stage('Rollback — revert GitOps repo') {
        withCredentials([string(credentialsId: 'github-token', variable: 'GIT_TOKEN')]) {
            sh """
                rm -rf gitops-workspace
                git clone https://${GIT_TOKEN}@github.com/${gitOpsRepo}.git gitops-workspace
                cd gitops-workspace

                git config user.email "jenkins-ci@ai-incubator.internal"
                git config user.name  "Jenkins CI"

                git revert --no-edit HEAD

                git push origin main

                echo "⚠️ Rollback triggered — reverted last commit, ArgoCD will sync previous version"
            """
        }
    }
}
