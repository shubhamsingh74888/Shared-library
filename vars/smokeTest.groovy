def call(Map config) {
    String url        = config.url
    Integer retries    = config.get('retries', 5)
    Integer waitSeconds = config.get('waitSeconds', 10)

    stage('Smoke Test') {
        sh """
            for i in \$(seq 1 ${retries}); do
                STATUS=\$(curl -s -o /dev/null -w "%{http_code}" ${url})
                if [ "\$STATUS" = "200" ]; then
                    echo "✅ Smoke test passed — service is healthy (HTTP \$STATUS)"
                    exit 0
                fi
                echo "Attempt \$i/${retries}: got HTTP \$STATUS, retrying in ${waitSeconds}s..."
                sleep ${waitSeconds}
            done
            echo "❌ Smoke test failed — service did not return HTTP 200 after ${retries} attempts"
            exit 1
        """
    }
}
