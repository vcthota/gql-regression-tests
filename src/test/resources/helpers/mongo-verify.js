function() {
  var MongoDBHelper = Java.type('com.graphql.regression.helpers.MongoDBHelper');
  
  // Initialize MongoDB connection
  MongoDBHelper.initMongo(karate.get('mongoUri'));
  
  // Extract operation name from request (if available)
  var operationName = 'UnnamedOperation';
  if (karate.get('request') && karate.get('request').operationName) {
    operationName = karate.get('request').operationName;
  }
  
  // Get the response
  var response = karate.get('response');
  
  // Create payload document
  var payload = {
    operationName: operationName,
    query: karate.get('request').query,
    variables: karate.get('request').variables,
    response: response.data,
    timestamp: new java.util.Date(),
    status: response.errors ? 'ERROR' : 'SUCCESS'
  };
  
  // Insert into MongoDB
  var doc = MongoDBHelper.insertPayload(
    karate.get('mongoDb'),
    karate.get('mongoCollection'),
    payload
  );
  
  karate.log('Payload captured in MongoDB:', doc);
  
  // Close MongoDB connection
  MongoDBHelper.closeMongo();
  
  return true;
}
