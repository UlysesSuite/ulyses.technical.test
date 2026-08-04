pipeline {
    agent any

    environment {
        VERSION_FILE = "version.txt"
    }

    triggers {
        githubPush()
    }
    
    stages {
        stage('Load Version') {
            steps {
                script {
                    if (!fileExists(env.VERSION_FILE)) {
                        writeFile file: env.VERSION_FILE, text: "0.0.0"
                    }

                    def raw = readFile(env.VERSION_FILE).trim()
                    echo "Current version: ${raw}"

                    def parts = raw.tokenize('.')
                    env.MAJOR = parts[0].toInteger()
                    env.MINOR = parts[1].toInteger()
                    env.PATCH = parts[2].toInteger()
                }
            }
        }

        stage('Increment Version') {
            steps {
                script {
                    env.PATCH = env.PATCH.toInteger() + 1

                    if (env.PATCH.toInteger() >= 10) {
                        env.PATCH = 0
                        env.MINOR = env.MINOR.toInteger() + 1
                    }
                    
                    if(env.MINOR.toInteger() >= 10) {
                        en.MINOR = 0
                        env.MAJOR = env.MAJOR.toInteger() + 1
                    }

                    env.NEW_VERSION = "${env.MAJOR}.${env.MINOR}.${env.PATCH}"
                    echo "New version: ${env.NEW_VERSION}"

                    writeFile file: env.VERSION_FILE, text: env.NEW_VERSION
                }
            }
        }

        stage('Build SNAPSHOT or RELEASE') {
            steps {
                script {
                    if (env.BRANCH_NAME == "master") {
                        env.FINAL_VERSION = env.NEW_VERSION
                        echo "Building RELEASE ${env.FINAL_VERSION}"
                        sh "mvn -B -Drevision=${env.FINAL_VERSION} clean package"
                    } else {
                        env.FINAL_VERSION = "${env.NEW_VERSION}-SNAPSHOT"
                        echo "Building SNAPSHOT ${env.FINAL_VERSION}"
                        sh "mvn -B -Drevision=${env.FINAL_VERSION} clean package"
                    }
                }
            }
        }

        stage('Tag Release') {
            when {
                branch 'feature/0US01-zelmad_ulyses_test'
            }
            steps {
                script {
                    sh """
                        git config user.email "zelmadmohamed1994@gmail.com"
                        git config user.name "ZELMADM"
                        git add ${env.VERSION_FILE}
                        git commit -m "Release ${env.FINAL_VERSION}"
                        git tag -a v${env.FINAL_VERSION} -m "Release ${env.FINAL_VERSION}"
                        git push origin main --tags
                    """
                }
            }
        }
    }

    post {
        always {
            echo "Build version: ${env.FINAL_VERSION}"
        }
    }
}
