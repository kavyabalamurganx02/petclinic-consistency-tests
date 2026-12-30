# Builds the official Spring PetClinic Angular app and serves it with nginx.
#
# Why not use the project's own Dockerfile? It copies the build output one folder
# too high (dist/ instead of dist/browser/), so nginx shows its default
# "Welcome to nginx!" page instead of the app.

FROM node:24-alpine AS build
RUN apk add --no-cache git
WORKDIR /workspace
RUN git clone --depth 1 https://github.com/spring-petclinic/spring-petclinic-angular.git .
RUN npm ci && npm run build -- --configuration production

FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/dist/browser/ /usr/share/nginx/html/
EXPOSE 8080
