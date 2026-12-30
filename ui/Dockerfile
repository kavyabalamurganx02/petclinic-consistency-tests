# Builds the official Spring PetClinic Angular app and serves it with nginx.
#
# Why not use the project's own Dockerfile? It copies the build output one folder
# too high (dist/ instead of dist/browser/), so nginx shows its default
# "Welcome to nginx!" page instead of the app.

FROM node:24-alpine AS build
RUN apk add --no-cache git
WORKDIR /workspace
# Pinned to one commit (2026-12-24), so a change in the app cannot break the tests unnoticed.
ARG PETCLINIC_UI_COMMIT=ca185ae6221dbe365f683bf5f339e8e949eb7000
RUN git init -q \
    && git fetch -q --depth 1 https://github.com/spring-petclinic/spring-petclinic-angular.git "$PETCLINIC_UI_COMMIT" \
    && git checkout -q FETCH_HEAD
RUN npm ci && npm run build -- --configuration production

FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/dist/browser/ /usr/share/nginx/html/
EXPOSE 8080
