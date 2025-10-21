# fruits-api


## How to build

```
oc login
export OCP_TOKEN=$(oc whoami -t)
podman login -u openshift -p $OCP_TOKEN default-route-openshift-image-registry.apps.openshift.daytwo.cloud
```

```
echo "Building the application..."
./mvnw clean package

echo "Building the container image..."
podman build -t fruits-api -f src/main/docker/Dockerfile.jvm .

echo "Tagging the container image..."
podman tag fruits-api default-route-openshift-image-registry.apps.openshift.daytwo.cloud/fruits-api/fruits-api:latest

echo "Pushing the container image to the registry..."
podman push fruits-api default-route-openshift-image-registry.apps.openshift.daytwo.cloud/fruits-api/fruits-api:latest

echo "Applying the manifests..."
oc new-project fruits-api
oc apply -k src/manifests
```

## Howe to test
Environment variables to test:

```
export KEYCLOAK_HOSTNAME=sso.apps.openshift.daytwo.cloud
export REALM=fruits
export CLIENT_ID=fruits-api
export CLIENT_SECRET=xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
export USER=xxxxxxx
export PASSWORD=xxxxxxx
export KEYCLOAK_ENDPOINT=https://${KEYCLOAK_HOSTNAME}/realms/${REALM}/protocol/openid-connect/token
```

User should have "user" and "admin" Roles on Keycloak.

3scale config:

```
export API_URL=https://fruits-api-fruits-api.apps.openshift.daytwo.cloud
export 3SCALE_API_URL=https://fruits-api-3scale-apicast-staging.apps.openshift.daytwo.cloud/fruits
```

Login with a Keycloak user to get a token:

```
export TOKEN=$(curl -sk \
    -X POST ${KEYCLOAK_ENDPOINT} \
    -u "${CLIENT_ID}:${CLIENT_SECRET}" \
    -H "Content-Type: application/x-www-form-urlencoded" \
    -d "username=${USER}&password=${PASSWORD}&grant_type=password" | jq --raw-output '.access_token')
```

Test without 3scale:

```
GET:
curl -sk ${API_URL} | jq

GET WITH TOKEN:
curl -sk -H "Authorization: Bearer $TOKEN" ${API_URL}/secure | jq

POST:
curl -sk ${API_URL} \
     -X POST \
     -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" \
     -d '{"name":"ORANGE","color":"orange"}'
```

Test with 3scale:

```
GET:
curl -sk "${3SCALE_API_URL}?user_key=${API_KEY}" | jq

POST:
curl -sk ${3SCALE_API_URL}?user_key=${API_KEY} \
     -X POST \
     -H "Authorization: Bearer $TOKEN" \
     -H "Content-Type: application/json" \
     -d '{"name":"PEAR","color":"green"}' | jq
```
