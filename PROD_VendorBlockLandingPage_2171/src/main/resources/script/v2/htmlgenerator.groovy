def processData(def message) {
    
    // 1. Grab the token from the URL
    def queryToken = message.getHeader("CamelHttpQuery", String.class) ?: ""
    
    // 2. Define the exact URLs for your two final iFlows
    def approveUrl = "https://dev-tenant.test03.apimanagement.eu10.hana.ondemand.com:443/public/prodvendorblockapprove2171?${queryToken}"
    def rejectUrl  = "https://dev-tenant.test03.apimanagement.eu10.hana.ondemand.com:443/public/prodvendorblockreject2171?${queryToken}"
    // 3. Build the pure HTML Gateway Page
    def html = """
    <!DOCTYPE html>
    <html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Vendor Block Request</title>
        <style>
            body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f6f8; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
            .card { background-color: white; padding: 40px 50px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.1); text-align: center; max-width: 450px; border-top: 5px solid #1f2d3d; }
            h2 { color: #1f2d3d; margin-top: 0; }
            p { color: #5c6873; line-height: 1.5; margin-bottom: 30px; font-size: 15px; }
            .btn-container { display: flex; gap: 15px; justify-content: center; }
            .form-inline { display: inline-block; width: 100%; margin: 0; }
            .btn { padding: 12px 24px; border: none; border-radius: 6px; font-size: 15px; font-weight: bold; cursor: pointer; transition: opacity 0.2s; color: white; width: 100%; }
            .btn:hover { opacity: 0.85; }
            .btn-approve { background-color: #28a745; }
            .btn-reject { background-color: #dc3545; }
        </style>
    </head>
    <body>
        <div class="card">
            <h2>Vendor Block Action Required</h2>
            <p>Please review the requested vendor blocks. Choose whether to approve and apply these changes in S/4HANA, or reject the request entirely.</p>
            
            <div class="btn-container">
                <!-- Submits a POST request to the APPROVE iFlow -->
                <form class="form-inline" method="POST" action="${approveUrl}">
                    <button type="submit" class="btn btn-approve">✔️ Approve</button>
                </form>
                
                <!-- Submits a POST request to the REJECT iFlow -->
                <form class="form-inline" method="POST" action="${rejectUrl}">
                    <button type="submit" class="btn btn-reject">❌ Reject</button>
                </form>
            </div>
        </div>
    </body>
    </html>
    """
    
    // 4. Send the HTML back to the browser
    message.setBody(html)
    message.setHeader("Content-Type", "text/html")
    
    return message
}