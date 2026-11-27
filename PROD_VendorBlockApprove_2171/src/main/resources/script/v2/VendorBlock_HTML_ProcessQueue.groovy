// This is Groovy Flowstep Version 2.x, running with Groovy runtime 4, Downgrade the script if older behaviour needed.

package script.v2


def processData(def message) {
    def html = """
    <!DOCTYPE html>
    <html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Processing Started</title>
        <style>
            body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f6f8; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
            .card { background-color: white; padding: 40px 50px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.1); text-align: center; max-width: 480px; border-top: 5px solid #17a2b8; }
            .icon { width: 64px; height: 64px; background-color: #e0f3f8; color: #17a2b8; border-radius: 50%; display: flex; justify-content: center; align-items: center; margin: 0 auto 20px; font-size: 32px; }
            h2 { color: #1f2d3d; margin-top: 0; margin-bottom: 15px;}
            p { color: #5c6873; line-height: 1.6; margin-bottom: 20px; font-size: 15px; }
            .footer { font-size: 13px; color: #8a94a6; font-style: italic; border-top: 1px solid #e5e9ef; padding-top: 15px; }
        </style>
    </head>
    <body>
        <div class="card">
            <div class="icon">⏳</div>
            <h2>Processing Started</h2>
            <p>The vendor block request has been securely verified and is now running in the background.</p>
            <p>It will take a few minutes to process all records in S/4HANA. <strong>A detailed CSV audit log will be emailed to you once the execution is fully complete.</strong></p>
            
            <div class="footer">You may now safely close this window.</div>
        </div>
    </body>
    </html>
    """
    
    message.setBody(html)
    message.setHeader("Content-Type", "text/html")
    return message
}
