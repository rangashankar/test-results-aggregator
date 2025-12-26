import groovy.json.JsonBuilder
import groovy.xml.XmlSlurper

if (args.length < 8) {
    System.err.println("Usage: groovy ingest.groovy <junitXmlDir> <apiUrl> <apiKey> <env> <stage> <pipelineId> <jobName> <buildNumber>")
    System.exit(1)
}

def junitDir = new File(args[0])
def apiUrl = args[1]
def apiKey = args[2]
def environment = args[3]
def stage = args[4]
def pipelineId = args[5]
def jobName = args[6]
def buildNumber = args[7]

def tests = []
int total = 0
int passed = 0
int failed = 0
int skipped = 0
long durationMs = 0

def xmlFiles = junitDir.listFiles().findAll { it.name.endsWith('.xml') }
xmlFiles.each { file ->
    def xml = new XmlSlurper().parse(file)
    xml.'**'.findAll { it.name() == 'testcase' }.each { tc ->
        total++
        def status = 'passed'
        def errorType = null
        def errorMessage = null
        def stackTrace = null
        if (tc.failure.size() > 0 || tc.error.size() > 0) {
            status = 'failed'
            failed++
            def err = tc.failure.size() > 0 ? tc.failure[0] : tc.error[0]
            errorType = err.@type?.text()
            errorMessage = err.@message?.text()
            stackTrace = err.text()
        } else if (tc.skipped.size() > 0) {
            status = 'skipped'
            skipped++
        } else {
            passed++
        }

        def timeSeconds = tc.@time?.text() ? (tc.@time.toBigDecimal()) : 0
        def testDurationMs = (timeSeconds * 1000).toLong()
        durationMs += testDurationMs

        tests << [
            suite: tc.parent().@name?.text() ?: 'default',
            className: tc.@classname?.text() ?: 'unknown',
            name: tc.@name?.text() ?: 'unknown',
            status: status,
            durationMs: testDurationMs,
            errorType: errorType,
            errorMessage: errorMessage,
            stackTrace: stackTrace
        ]
    }
}

def payload = [
    jenkinsJobName: jobName,
    jenkinsBuildNumber: buildNumber as long,
    pipelineId: pipelineId,
    environment: environment,
    stage: stage,
    runAt: new Date().format("yyyy-MM-dd'T'HH:mm:ss'Z'", TimeZone.getTimeZone("UTC")),
    summary: [
        total: total,
        passed: passed,
        failed: failed,
        skipped: skipped,
        durationMs: durationMs
    ],
    tests: tests
]

def json = new JsonBuilder(payload).toPrettyString()
new File("test-results-payload.json").text = json

println("Wrote test-results-payload.json with ${tests.size()} tests")
println("POST ${apiUrl}/api/test-runs")
println("curl -H 'X-API-Key: ***' -H 'Content-Type: application/json' -d @test-results-payload.json ${apiUrl}/api/test-runs")
