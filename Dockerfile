FROM nginx:stable-alpine
COPY docker/nginx.conf /etc/nginx/conf.d/default.conf
COPY --chown=nginx:nginx dist/ /usr/share/nginx/html/gis/
RUN find /usr/share/nginx/html/gis -type d -exec chmod 755 {} + \
    && find /usr/share/nginx/html/gis -type f -exec chmod 644 {} +
EXPOSE 2361
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD wget -q -O /dev/null http://127.0.0.1:2361/health || exit 1
CMD ["nginx", "-g", "daemon off;"]
