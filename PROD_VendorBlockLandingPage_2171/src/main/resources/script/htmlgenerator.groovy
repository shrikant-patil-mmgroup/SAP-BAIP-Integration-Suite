import com.sap.gateway.ip.core.customdev.util.Message

def Message processData(Message message) {
    
    // 1. Grab the token directly from the system header
    def queryToken = message.getHeader("CamelHttpQuery", String.class) ?: ""
    
    // 2. Define the execution URL (Replace YOUR_DOMAIN with your actual host)
    // We dynamically inject the token right into the string
    def postUrl = "https://YOUR_DOMAIN.hana.ondemand.com/public/vendorblockapprove?${queryToken}"
    
    // 3. Build the HTML Page
    def html = """
    <!DOCTYPE html>
    <html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Vendor Block Approval</title>
        <style>
            body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f6f8; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
            .card { background-color: white; padding: 40px 50px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.1); text-align: center; max-width: 400px; border-top: 5px solid #0070f2; }
            h2 { color: #1f2d3d; margin-top: 0; }
            p { color: #5c6873; line-height: 1.5; margin-bottom: 30px; }
            .btn { background-color: #0070f2; color: white; padding: 14px 28px; border: none; border-radius: 6px; font-size: 16px; font-weight: bold; cursor: pointer; transition: background-color 0.2s; width: 100%; }
            .btn:hover { background-color: #005bc4; }
        </style>
    </head>
    <body>
        <div class="card">
            <h2>Approve Vendor Block</h2>
            <p>You have been requested to execute a vendor block in S/4HANA. Please confirm to proceed.</p>
            
            <!-- The form submits a POST request to your Execution iFlow -->
            <form method="POST" action="${postUrl}">
                <button type="submit" class="btn">Execute Block</button>
            </form>
        </div>
    </body>
    </html>
    """
    
    // 4. Send the HTML back to the browser
    message.setBody(html)
    message.setHeader("Content-Type", "text/html")
    
    return message
}