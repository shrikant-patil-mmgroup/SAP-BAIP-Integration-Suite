// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

package script.v2


def processData(def message) {
    def html = """
    <!DOCTYPE html>
    <html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Request Rejected</title>
        <style>
            body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f6f8; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
            .card { background-color: white; padding: 40px 50px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.1); text-align: center; max-width: 480px; border-top: 5px solid #dc3545; }
            .icon { width: 64px; height: 64px; background-color: #f8d7da; color: #dc3545; border-radius: 50%; display: flex; justify-content: center; align-items: center; margin: 0 auto 20px; font-size: 32px; font-weight: bold; }
            h2 { color: #1f2d3d; margin-top: 0; margin-bottom: 15px;}
            p { color: #5c6873; line-height: 1.6; margin-bottom: 20px; font-size: 15px; }
            .footer { font-size: 13px; color: #8a94a6; font-style: italic; border-top: 1px solid #e5e9ef; padding-top: 15px; }
        </style>
    </head>
    <body>
        <div class="card">
            <!-- Using an HTML entity for the X to completely avoid SAP CPI encoding glitches -->
            <div class="icon">&#10006;</div>
            <h2>Request Rejected</h2>
            <p>The inactive supplier block request has been successfully rejected.</p>
            <p><strong>No updates have been made to the vendor master data in S/4HANA.</strong> A notification email has been generated confirming this cancellation.</p>
            
            <div class="footer">You may now safely close this window.</div>
        </div>
    </body>
    </html>
    """
    
    message.setBody(html)
    
    // This exact line forces the browser to render it as a webpage
    message.setHeader("Content-Type", "text/html; charset=UTF-8")
    
    return message
}
